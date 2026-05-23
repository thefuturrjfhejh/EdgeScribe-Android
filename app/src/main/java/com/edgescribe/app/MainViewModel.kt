package com.edgescribe.app

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.edgescribe.app.audio.AudioRecorderManager
import com.edgescribe.app.data.HistoryRepository
import com.edgescribe.app.data.ModelRepository
import com.edgescribe.app.data.SettingsRepository
import com.edgescribe.app.model.AppTab
import com.edgescribe.app.model.AppUiState
import com.edgescribe.app.model.IslandSize
import com.edgescribe.app.model.PermissionSnapshot
import com.edgescribe.app.model.SupportedLanguages
import com.edgescribe.app.runtime.OfficialRuntimeSupport
import com.edgescribe.app.runtime.RuntimeCoordinator
import com.edgescribe.app.runtime.TranscriptionResult
import com.edgescribe.app.service.EdgeScribeAccessibilityService
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsRepository = SettingsRepository(application)
    private val historyRepository = HistoryRepository(application)
    private val modelRepository = ModelRepository(application)
    private val recorderManager = AudioRecorderManager(application)
    private val runtimeCoordinator = RuntimeCoordinator(application)

    private val selectedTab = MutableStateFlow(AppTab.WHITEBOARD)
    private val transcriptText = MutableStateFlow("")
    private val statusMessage = MutableStateFlow(
        "Import a .task or .litertlm bundle to start local dictation."
    )
    private val isRecording = MutableStateFlow(false)
    private val isProcessing = MutableStateFlow(false)
    private val permissionSnapshot = MutableStateFlow(
        PermissionSnapshot(
            microphoneGranted = false,
            overlayGranted = false,
            accessibilityGranted = false
        )
    )

    val uiState = combine(
        combine(
            settingsRepository.settingsFlow,
            historyRepository.history,
            modelRepository.models,
            selectedTab,
            transcriptText
        ) { settings, history, models, tab, transcript ->
            PrimaryUiInputs(
                settings = settings,
                history = history,
                models = models,
                tab = tab,
                transcript = transcript
            )
        },
        combine(
            statusMessage,
            isRecording,
            isProcessing,
            recorderManager.microphoneLevel,
            permissionSnapshot
        ) { status, recording, processing, micLevel, permissions ->
            SecondaryUiInputs(
                status = status,
                recording = recording,
                processing = processing,
                micLevel = micLevel,
                permissions = permissions
            )
        }
    ) { primary, secondary ->
        val selectedModel = primary.models.firstOrNull { it.id == primary.settings.selectedModelId }
        AppUiState(
            tab = primary.tab,
            settings = primary.settings,
            permissionSnapshot = secondary.permissions,
            transcriptText = primary.transcript,
            statusMessage = secondary.status,
            history = primary.history,
            models = primary.models,
            selectedModel = selectedModel,
            isRecording = secondary.recording,
            isProcessing = secondary.processing,
            microphoneLevel = secondary.micLevel
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState()
    )

    fun updatePermissionSnapshot(snapshot: PermissionSnapshot) {
        permissionSnapshot.value = snapshot
    }

    fun completeOnboarding() {
        settingsRepository.setOnboardingCompleted(true)
        statusMessage.value = "Onboarding complete. EdgeScribe is ready for local capture."
    }

    fun selectTab(tab: AppTab) {
        selectedTab.value = tab
    }

    fun setOverlayEnabled(enabled: Boolean) {
        settingsRepository.setOverlayEnabled(enabled)
    }

    fun setPolishText(enabled: Boolean) {
        settingsRepository.setPolishText(enabled)
    }

    fun setOverlayOpacity(value: Float) {
        settingsRepository.setOverlayOpacity(value)
    }

    fun setIslandSize(size: IslandSize) {
        settingsRepository.setIslandSize(size)
    }

    fun setAccessibilityShortcutEnabled(enabled: Boolean) {
        settingsRepository.setAccessibilityShortcutEnabled(enabled)
    }

    fun setSelectedLanguage(language: String) {
        if (language in SupportedLanguages) {
            settingsRepository.setSelectedLanguage(language)
        }
    }

    fun setSelectedModel(modelId: String) {
        settingsRepository.setSelectedModelId(modelId)
        val model = modelRepository.findById(modelId)
        statusMessage.value = if (model != null) {
            "${model.displayName} selected. ${OfficialRuntimeSupport.primaryModelLine(model)}."
        } else {
            "Select an imported model to continue."
        }
    }

    fun deleteModel(modelId: String) {
        viewModelScope.launch {
            modelRepository.deleteModel(modelId)
                .onSuccess { deleted ->
                    if (settingsRepository.snapshot().selectedModelId == deleted.id) {
                        settingsRepository.setSelectedModelId(null)
                    }
                    statusMessage.value = "${deleted.displayName} removed. Import the model again if you want to retry."
                }
                .onFailure { error ->
                    statusMessage.value = error.message ?: "Could not remove that model."
                }
        }
    }

    fun updateTranscriptText(text: String) {
        transcriptText.value = text
    }

    fun selectHistoryEntry(entryId: String) {
        val entry = uiState.value.history.firstOrNull { it.id == entryId } ?: return
        transcriptText.value = entry.text
        selectedTab.value = AppTab.WHITEBOARD
        statusMessage.value = "Loaded transcript from history."
    }

    fun importModel(uri: Uri) {
        viewModelScope.launch {
            modelRepository.importModel(uri)
                .onSuccess { model ->
                    settingsRepository.setSelectedModelId(model.id)
                    statusMessage.value = "${model.displayName} imported. ${OfficialRuntimeSupport.primaryModelLine(model)}."
                }
                .onFailure { error ->
                    statusMessage.value = error.message ?: "Model import failed."
                }
        }
    }

    fun startRecording() {
        viewModelScope.launch {
            val settings = settingsRepository.snapshot()
            val selectedModel = modelRepository.findById(settings.selectedModelId)
            val modelFileAvailable = selectedModel?.absolutePath?.let { File(it).exists() } ?: false
            val blocker = OfficialRuntimeSupport.dictationStartBlocker(
                permissions = permissionSnapshot.value,
                selectedModel = selectedModel,
                modelFileAvailable = modelFileAvailable
            )
            if (blocker != null) {
                Log.w(TAG, "Dictation blocked before recording: $blocker")
                statusMessage.value = blocker
                if (selectedModel == null || !modelFileAvailable) {
                    selectedTab.value = AppTab.SETTINGS
                }
                return@launch
            }

            statusMessage.value = "Starting microphone capture..."
            recorderManager.start()
                .onSuccess {
                    isRecording.value = true
                    Log.i(TAG, "Microphone capture started")
                    statusMessage.value = "Listening on device..."
                }
                .onFailure { error ->
                    Log.e(TAG, "Microphone capture failed", error)
                    statusMessage.value = error.message ?: "Microphone capture failed."
                }
        }
    }

    fun stopRecordingAndTranscribe() {
        viewModelScope.launch {
            isRecording.value = false
            isProcessing.value = true
            statusMessage.value = "Stopping recording..."

            val audioFile = recorderManager.stop()
                .getOrElse { error ->
                    isProcessing.value = false
                    statusMessage.value = error.message ?: "Could not stop microphone capture."
                    return@launch
                }

            val settings = settingsRepository.snapshot()
            val selectedModel = modelRepository.findById(settings.selectedModelId)
            statusMessage.value = "Captured ${audioFile.length().toReadableSize()} audio. Loading local model..."
            Log.i(TAG, "Captured audio file for transcription: ${audioFile.length()} bytes, model=${selectedModel?.displayName}")
            when (val result = runtimeCoordinator.transcribe(audioFile, selectedModel, settings)) {
                is TranscriptionResult.Success -> {
                    Log.i(TAG, "Local transcription succeeded with ${selectedModel?.displayName}")
                    transcriptText.value = result.text
                    historyRepository.addTranscript(
                        text = result.text,
                        modelName = selectedModel?.displayName ?: "Unknown model",
                        sourceLabel = result.sourceLabel
                    )
                    statusMessage.value = "Transcript captured locally and saved to history."
                }

                is TranscriptionResult.Failure -> {
                    Log.e(TAG, "Local transcription failed: ${result.message}")
                    statusMessage.value = result.message
                }
            }

            isProcessing.value = false
        }
    }

    fun refurbishTranscriptLocally() {
        val original = transcriptText.value
        if (original.isBlank()) {
            statusMessage.value = "There is no transcript text to refurbish yet."
            return
        }
        transcriptText.value = original
            .replace(Regex("\\s+"), " ")
            .replace(" .", ".")
            .trim()
        statusMessage.value = "Transcript spacing cleaned locally."
    }

    fun clearTranscript() {
        transcriptText.value = ""
        statusMessage.value = "Whiteboard cleared."
    }

    fun setAutoTranslationEnabled(enabled: Boolean) {
        val nextLanguage = if (enabled) {
            if (settingsRepository.snapshot().selectedLanguage == "Auto") "English" else settingsRepository.snapshot().selectedLanguage
        } else {
            "Auto"
        }
        settingsRepository.setSelectedLanguage(nextLanguage)
        statusMessage.value = if (enabled) {
            "Translation target set to $nextLanguage."
        } else {
            "Dictation will stay in the spoken language."
        }
    }

    fun pasteTranscriptIntoFocusedField() {
        val text = transcriptText.value.trim()
        if (text.isBlank()) {
            statusMessage.value = "There is no transcript text to paste yet."
            return
        }
        val pasted = EdgeScribeAccessibilityService.pasteTextIntoFocusedField(getApplication(), text)
        statusMessage.value = if (pasted) {
            "Transcript pasted into the active field."
        } else {
            "Enable the accessibility service to paste into other apps."
        }
    }
}

private const val TAG = "EdgeScribe"

private fun Long.toReadableSize(): String {
    if (this < 1024L) return "$this B"
    val kb = this / 1024.0
    if (kb < 1024.0) return String.format(java.util.Locale.US, "%.1f KB", kb)
    return String.format(java.util.Locale.US, "%.2f MB", kb / 1024.0)
}

private data class PrimaryUiInputs(
    val settings: com.edgescribe.app.model.UserSettings,
    val history: List<com.edgescribe.app.model.TranscriptEntry>,
    val models: List<com.edgescribe.app.model.ImportedModel>,
    val tab: AppTab,
    val transcript: String
)

private data class SecondaryUiInputs(
    val status: String,
    val recording: Boolean,
    val processing: Boolean,
    val micLevel: Float,
    val permissions: PermissionSnapshot
)
