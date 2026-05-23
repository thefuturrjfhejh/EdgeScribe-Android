package com.edgescribe.app.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.edgescribe.app.MainActivity
import com.edgescribe.app.R
import com.edgescribe.app.audio.AudioRecorderManager
import com.edgescribe.app.data.HistoryRepository
import com.edgescribe.app.data.ModelRepository
import com.edgescribe.app.data.SettingsRepository
import com.edgescribe.app.runtime.RuntimeCoordinator
import com.edgescribe.app.runtime.TranscriptionResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

class FloatingIslandService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())

    private lateinit var windowManager: WindowManager
    private lateinit var recorderManager: AudioRecorderManager
    private lateinit var runtimeCoordinator: RuntimeCoordinator
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var modelRepository: ModelRepository
    private lateinit var historyRepository: HistoryRepository

    private var overlayView: FrameLayout? = null
    private var iconView: ImageView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isRecording = false
    private var pulseUp = true

    override fun onCreate() {
        super.onCreate()
        recorderManager = AudioRecorderManager(this)
        runtimeCoordinator = RuntimeCoordinator(this)
        settingsRepository = SettingsRepository(this)
        modelRepository = ModelRepository(this)
        historyRepository = HistoryRepository(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            removeOverlay()
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        ensureNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Floating dictation is ready."))
        showOverlay()
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        removeOverlay()
        super.onDestroy()
    }

    private fun showOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val settings = settingsRepository.snapshot()
        val sizePx = (settings.islandSize.bubbleDp * resources.displayMetrics.density).roundToInt()

        val existingRoot = overlayView
        if (existingRoot != null) {
            existingRoot.background = bubbleDrawable(sizePx, settings.overlayOpacity, isRecording)
            existingRoot.alpha = settings.overlayOpacity.coerceIn(0.58f, 1f)
            existingRoot.setOnTouchListener(DragTouchListener(sizePx))
            iconView?.layoutParams = FrameLayout.LayoutParams(sizePx / 2, sizePx / 2, Gravity.CENTER)
            layoutParams?.let { params ->
                params.width = sizePx
                params.height = sizePx
                windowManager.updateViewLayout(existingRoot, params)
            }
            return
        }

        val root = FrameLayout(this).apply {
            background = bubbleDrawable(sizePx, settings.overlayOpacity, false)
            elevation = 28f
            alpha = settings.overlayOpacity.coerceIn(0.58f, 1f)
        }

        val icon = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_btn_speak_now)
            setColorFilter(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            layoutParams = FrameLayout.LayoutParams(sizePx / 2, sizePx / 2, Gravity.CENTER)
        }
        root.addView(icon)
        root.setOnTouchListener(DragTouchListener(sizePx))

        layoutParams = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 44
            y = 260
        }

        overlayView = root
        iconView = icon
        windowManager.addView(root, layoutParams)
    }

    private fun toggleRecording() {
        if (isRecording) {
            stopAndTranscribeFromOverlay()
        } else {
            startOverlayRecording()
        }
    }

    private fun startOverlayRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            showToast("Open EdgeScribe once and allow microphone access.")
            launchMain()
            return
        }

        scope.launch {
            recorderManager.start()
                .onSuccess {
                    isRecording = true
                    updateOverlayRecordingState(true)
                    updateNotification("Listening. Tap the island again to transcribe.")
                }
                .onFailure { error ->
                    showToast(error.message ?: "Microphone capture failed.")
                }
        }
    }

    private fun stopAndTranscribeFromOverlay() {
        scope.launch {
            isRecording = false
            updateOverlayRecordingState(false)
            updateNotification("Processing local transcription...")

            val audioFile = recorderManager.stop()
                .getOrElse { error ->
                    showToast(error.message ?: "Could not stop recording.")
                    updateNotification("Floating dictation is ready.")
                    return@launch
                }

            val settings = settingsRepository.snapshot()
            val model = modelRepository.findById(settings.selectedModelId)
            when (val result = runtimeCoordinator.transcribe(audioFile, model, settings)) {
                is TranscriptionResult.Success -> {
                    historyRepository.addTranscript(
                        text = result.text,
                        modelName = model?.displayName ?: "Unknown model",
                        sourceLabel = result.sourceLabel
                    )
                    val pasted = EdgeScribeAccessibilityService.pasteTextIntoFocusedField(this@FloatingIslandService, result.text)
                    showToast(if (pasted) "Transcript pasted." else "Transcript saved. Tap a text field or enable accessibility to paste.")
                    updateNotification("Last transcript captured locally.")
                }

                is TranscriptionResult.Failure -> {
                    showToast(result.message)
                    updateNotification("Floating dictation is ready.")
                }
            }
        }
    }

    private fun updateOverlayRecordingState(recording: Boolean) {
        val root = overlayView ?: return
        val size = root.width.takeIf { it > 0 } ?: return
        root.background = bubbleDrawable(size, settingsRepository.snapshot().overlayOpacity, recording)
        if (recording) {
            pulseIsland()
        } else {
            root.animate().scaleX(1f).scaleY(1f).setDuration(160).start()
        }
    }

    private fun pulseIsland() {
        val root = overlayView ?: return
        if (!isRecording) return
        val target = if (pulseUp) 1.10f else 0.96f
        pulseUp = !pulseUp
        root.animate()
            .scaleX(target)
            .scaleY(target)
            .setDuration(620)
            .withEndAction { pulseIsland() }
            .start()
    }

    private fun removeOverlay() {
        overlayView?.let {
            runCatching { windowManager.removeView(it) }
        }
        overlayView = null
        iconView = null
        layoutParams = null
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun bubbleDrawable(sizePx: Int, opacity: Float, recording: Boolean): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            colors = if (recording) {
                intArrayOf(
                    Color.argb((opacity * 245).roundToInt(), 178, 248, 255),
                    Color.argb((opacity * 238).roundToInt(), 64, 160, 255),
                    Color.argb((opacity * 210).roundToInt(), 48, 236, 172)
                )
            } else {
                intArrayOf(
                    Color.argb((opacity * 220).roundToInt(), 255, 255, 255),
                    Color.argb((opacity * 200).roundToInt(), 115, 227, 255),
                    Color.argb((opacity * 178).roundToInt(), 45, 110, 178)
                )
            }
            gradientType = GradientDrawable.RADIAL_GRADIENT
            gradientRadius = sizePx * 0.86f
            setStroke((1.2f * resources.displayMetrics.density).roundToInt(), Color.argb(120, 255, 255, 255))
        }
    }

    private fun buildNotification(text: String) = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle(getString(R.string.app_name))
        .setContentText(text)
        .setSmallIcon(android.R.drawable.ic_btn_speak_now)
        .setOngoing(true)
        .setContentIntent(
            PendingIntent.getActivity(
                this,
                100,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    private fun updateNotification(text: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "EdgeScribe overlay",
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)
    }

    private fun launchMain() {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(launchIntent)
    }

    private fun showToast(message: String) {
        mainHandler.post {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private inner class DragTouchListener(private val sizePx: Int) : View.OnTouchListener {
        private var startX = 0
        private var startY = 0
        private var initialX = 0f
        private var initialY = 0f
        private var moved = false

        override fun onTouch(view: View, event: MotionEvent): Boolean {
            val params = layoutParams ?: return false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    initialX = event.rawX
                    initialY = event.rawY
                    moved = false
                    return true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - initialX
                    val dy = event.rawY - initialY
                    if (abs(dx) > sizePx * 0.12f || abs(dy) > sizePx * 0.12f) {
                        moved = true
                    }
                    params.x = (startX - dx.roundToInt()).coerceAtLeast(0)
                    params.y = (startY + dy.roundToInt()).coerceAtLeast(0)
                    windowManager.updateViewLayout(view, params)
                    return true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) toggleRecording()
                    return true
                }
            }
            return true
        }
    }

    companion object {
        private const val CHANNEL_ID = "edgescribe_overlay"
        private const val NOTIFICATION_ID = 2207
        private const val ACTION_START = "com.edgescribe.app.overlay.START"
        private const val ACTION_STOP = "com.edgescribe.app.overlay.STOP"

        fun start(context: Context) {
            val intent = Intent(context, FloatingIslandService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingIslandService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
