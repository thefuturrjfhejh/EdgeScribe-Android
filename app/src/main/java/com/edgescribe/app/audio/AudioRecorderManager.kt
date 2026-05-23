package com.edgescribe.app.audio

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.sqrt

class AudioRecorderManager(context: Context) {
    private val applicationContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private var outputFile: File? = null
    private var outputStream: FileOutputStream? = null
    private var bytesWritten: Long = 0

    @Volatile
    private var captureActive = false

    private val _microphoneLevel = MutableStateFlow(0f)
    val microphoneLevel: StateFlow<Float> = _microphoneLevel

    suspend fun start(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (audioRecord != null) return@runCatching

            val bufferSize = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(SAMPLE_RATE)

            val recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )

            require(recorder.state == AudioRecord.STATE_INITIALIZED) {
                "Microphone could not be initialized."
            }

            val file = File(applicationContext.cacheDir, "capture-${System.currentTimeMillis()}.wav")
            val stream = FileOutputStream(file)
            stream.write(ByteArray(44))

            audioRecord = recorder
            outputFile = file
            outputStream = stream
            bytesWritten = 0
            captureActive = true

            recorder.startRecording()
            recordingJob = scope.launch {
                val buffer = ByteArray(bufferSize)
                while (captureActive) {
                    val read = runCatching { recorder.read(buffer, 0, buffer.size) }.getOrDefault(-1)
                    if (read <= 0) continue
                    outputStream?.write(buffer, 0, read)
                    bytesWritten += read
                    _microphoneLevel.value = computeRmsLevel(buffer, read)
                }
            }
        }
    }

    suspend fun stop(): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val recorder = audioRecord ?: error("Recorder is not running.")
            captureActive = false

            runCatching { recorder.stop() }
            recordingJob?.join()
            recorder.release()

            outputStream?.flush()
            outputStream?.close()

            val file = outputFile ?: error("No recording file was created.")
            WavWriter.rewriteHeader(
                path = file.absolutePath,
                pcmDataLength = bytesWritten,
                sampleRate = SAMPLE_RATE,
                channels = CHANNEL_COUNT,
                bitsPerSample = BITS_PER_SAMPLE
            )

            audioRecord = null
            recordingJob = null
            outputStream = null
            outputFile = null
            bytesWritten = 0
            _microphoneLevel.value = 0f

            file
        }
    }

    private fun computeRmsLevel(buffer: ByteArray, length: Int): Float {
        if (length < 2) return 0f
        var sum = 0.0
        var sampleCount = 0
        var index = 0
        while (index < length - 1) {
            val sample = ((buffer[index + 1].toInt() shl 8) or (buffer[index].toInt() and 0xFF)).toShort()
            sum += sample * sample
            sampleCount++
            index += 2
        }
        if (sampleCount == 0) return 0f
        val rms = sqrt(sum / sampleCount)
        return (rms / Short.MAX_VALUE).toFloat().coerceIn(0f, 1f)
    }

    companion object {
        private const val SAMPLE_RATE = 16_000
        private const val CHANNEL_COUNT: Short = 1
        private const val BITS_PER_SAMPLE: Short = 16
    }
}
