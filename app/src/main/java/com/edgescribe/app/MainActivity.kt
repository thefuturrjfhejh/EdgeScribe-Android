package com.edgescribe.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.edgescribe.app.model.PermissionSnapshot
import com.edgescribe.app.service.EdgeScribeAccessibilityService
import com.edgescribe.app.service.FloatingIslandService
import com.edgescribe.app.ui.EdgeScribeApp
import com.edgescribe.app.ui.EdgeScribeTheme

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<MainViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        refreshPermissionSnapshot()

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val lifecycleOwner = LocalLifecycleOwner.current

            val audioPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                refreshPermissionSnapshot()
                if (granted) {
                    viewModel.startRecording()
                }
            }

            val modelPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    viewModel.importModel(uri)
                }
            }

            LaunchedEffect(
                uiState.settings.overlayEnabled,
                uiState.permissionSnapshot.overlayGranted,
                uiState.settings.islandSize,
                uiState.settings.overlayOpacity
            ) {
                if (uiState.settings.overlayEnabled && uiState.permissionSnapshot.overlayGranted) {
                    FloatingIslandService.start(this@MainActivity)
                } else {
                    FloatingIslandService.stop(this@MainActivity)
                }
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        refreshPermissionSnapshot()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            EdgeScribeTheme {
                EdgeScribeApp(
                    uiState = uiState,
                    onCompleteOnboarding = viewModel::completeOnboarding,
                    onSelectTab = viewModel::selectTab,
                    onMicClick = {
                        if (uiState.isRecording) {
                            viewModel.stopRecordingAndTranscribe()
                        } else if (hasMicrophonePermission()) {
                            viewModel.startRecording()
                        } else {
                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onClearTranscript = viewModel::clearTranscript,
                    onToggleTranslation = viewModel::setAutoTranslationEnabled,
                    onTranscriptTextChange = viewModel::updateTranscriptText,
                    onToggleOverlay = viewModel::setOverlayEnabled,
                    onTogglePolish = viewModel::setPolishText,
                    onOverlayOpacityChange = viewModel::setOverlayOpacity,
                    onIslandSizeChange = viewModel::setIslandSize,
                    onAccessibilityShortcutChange = viewModel::setAccessibilityShortcutEnabled,
                    onLanguageSelected = viewModel::setSelectedLanguage,
                    onImportModel = { modelPickerLauncher.launch(arrayOf("*/*")) },
                    onSelectModel = viewModel::setSelectedModel,
                    onDeleteModel = viewModel::deleteModel,
                    onOpenOverlayPermission = {
                        startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:$packageName")
                            )
                        )
                    },
                    onOpenAccessibilitySettings = {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    },
                    onSelectHistoryEntry = viewModel::selectHistoryEntry
                )
            }
        }
    }

    private fun refreshPermissionSnapshot() {
        viewModel.updatePermissionSnapshot(
            PermissionSnapshot(
                microphoneGranted = hasMicrophonePermission(),
                overlayGranted = Settings.canDrawOverlays(this),
                accessibilityGranted = EdgeScribeAccessibilityService.isEnabled(this)
            )
        )
    }

    private fun hasMicrophonePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }
}
