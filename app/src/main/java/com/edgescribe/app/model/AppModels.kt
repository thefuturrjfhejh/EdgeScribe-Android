package com.edgescribe.app.model

enum class AppTab {
    WHITEBOARD,
    HISTORY,
    SETTINGS
}

enum class IslandSize(val label: String, val bubbleDp: Int) {
    SMALL("Small", 56),
    MEDIUM("Medium", 68),
    LARGE("Large", 82)
}

enum class RuntimeFamily(val label: String) {
    GOOGLE_AI_EDGE("Google AI Edge"),
    GGUF_ADAPTER("GGUF Adapter"),
    UNKNOWN("Unknown")
}

enum class ModelFormat(
    val extension: String,
    val runtimeFamily: RuntimeFamily,
    val isOfficialGooglePath: Boolean,
    val supportsAudio: Boolean
) {
    TASK(".task", RuntimeFamily.GOOGLE_AI_EDGE, true, true),
    LITERTLM(".litertlm", RuntimeFamily.GOOGLE_AI_EDGE, true, true),
    TFLITE(".tflite", RuntimeFamily.GOOGLE_AI_EDGE, true, false),
    GGUF(".gguf", RuntimeFamily.GGUF_ADAPTER, false, false),
    GGUP(".ggup", RuntimeFamily.GGUF_ADAPTER, false, false),
    UNKNOWN("", RuntimeFamily.UNKNOWN, false, false);

    companion object {
        fun fromFileName(fileName: String): ModelFormat {
            val lower = fileName.lowercase()
            return entries.firstOrNull { it != UNKNOWN && lower.endsWith(it.extension) } ?: UNKNOWN
        }
    }
}

data class ImportedModel(
    val id: String,
    val displayName: String,
    val fileName: String,
    val absolutePath: String,
    val importedAt: Long,
    val format: ModelFormat,
    val runtimeFamily: RuntimeFamily,
    val supportsAudioInput: Boolean,
    val isOfficialPath: Boolean
)

data class TranscriptEntry(
    val id: String,
    val text: String,
    val createdAt: Long,
    val modelName: String,
    val sourceLabel: String
)

data class UserSettings(
    val onboardingCompleted: Boolean = true,
    val overlayEnabled: Boolean = true,
    val polishText: Boolean = true,
    val overlayOpacity: Float = 0.8f,
    val islandSize: IslandSize = IslandSize.MEDIUM,
    val accessibilityShortcutEnabled: Boolean = false,
    val selectedLanguage: String = "Auto",
    val selectedModelId: String? = null
)

data class PermissionSnapshot(
    val microphoneGranted: Boolean,
    val overlayGranted: Boolean,
    val accessibilityGranted: Boolean
)

data class AppUiState(
    val tab: AppTab = AppTab.WHITEBOARD,
    val settings: UserSettings = UserSettings(),
    val permissionSnapshot: PermissionSnapshot = PermissionSnapshot(
        microphoneGranted = false,
        overlayGranted = false,
        accessibilityGranted = false
    ),
    val transcriptText: String = "",
    val statusMessage: String = "Import a .task or .litertlm bundle to prepare local dictation.",
    val history: List<TranscriptEntry> = emptyList(),
    val models: List<ImportedModel> = emptyList(),
    val selectedModel: ImportedModel? = null,
    val isRecording: Boolean = false,
    val isProcessing: Boolean = false,
    val microphoneLevel: Float = 0f
)

val SupportedLanguages = listOf(
    "Auto",
    "English",
    "Bangla",
    "Hindi",
    "Arabic",
    "Spanish",
    "French",
    "German",
    "Japanese"
)
