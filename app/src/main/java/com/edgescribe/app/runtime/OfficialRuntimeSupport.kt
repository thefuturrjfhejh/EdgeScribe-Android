package com.edgescribe.app.runtime

import com.edgescribe.app.model.ImportedModel
import com.edgescribe.app.model.ModelFormat
import com.edgescribe.app.model.PermissionSnapshot
import com.edgescribe.app.model.UserSettings

object OfficialRuntimeSupport {
    fun canRunInAppDictation(model: ImportedModel?): Boolean {
        if (model == null) return false
        return model.format == ModelFormat.TASK || model.format == ModelFormat.LITERTLM
    }

    fun buildTranscriptionPrompt(settings: UserSettings): String {
        val target = if (settings.selectedLanguage == "Auto") {
            "the spoken language"
        } else {
            settings.selectedLanguage
        }

        val action = if (settings.selectedLanguage == "Auto") {
            "Produce the exact transcript in the spoken language."
        } else {
            "Transcribe or translate the speech into $target."
        }

        val cleanup = if (settings.polishText) {
            "Apply light punctuation and spacing cleanup only."
        } else {
            "Keep the wording literal and minimally formatted."
        }

        return buildString {
            append("You are a local dictation engine. ")
            append(action)
            append(' ')
            append(cleanup)
            append(" Return only the exact transcript text in $target. ")
            append("Do not add commentary, labels, bullet points, timestamps, or explanations.")
        }
    }

    fun readinessProgress(
        permissions: PermissionSnapshot,
        selectedModel: ImportedModel?,
        modelFileAvailable: Boolean = selectedModel != null
    ): Int {
        var progress = 0
        if (permissions.microphoneGranted) progress += 25
        if (permissions.overlayGranted) progress += 20
        if (selectedModel != null && modelFileAvailable && canRunInAppDictation(selectedModel)) {
            progress += 45
        } else if (selectedModel != null && modelFileAvailable) {
            progress += 18
        }
        if (permissions.accessibilityGranted) progress += 10
        return progress.coerceAtMost(100)
    }

    fun dictationStartBlocker(
        permissions: PermissionSnapshot,
        selectedModel: ImportedModel?,
        modelFileAvailable: Boolean
    ): String? {
        if (!permissions.microphoneGranted) {
            return "Microphone permission is needed before dictation can start."
        }
        if (selectedModel == null) {
            return "Import a .task or .litertlm model before starting dictation."
        }
        if (!modelFileAvailable) {
            return "${selectedModel.displayName} is selected, but its local file is missing. Delete it and import the model again."
        }
        if (!canRunInAppDictation(selectedModel)) {
            return "${selectedModel.displayName} is imported, but this app can only dictate with .task or .litertlm bundles right now."
        }
        return null
    }

    fun translationEnabled(settings: UserSettings): Boolean = settings.selectedLanguage != "Auto"

    fun primaryModelLine(model: ImportedModel?): String {
        return when {
            model == null -> "Import a .task or .litertlm package"
            canRunInAppDictation(model) -> "Imported locally"
            model.format == ModelFormat.TFLITE -> "Needs a bundled .task or .litertlm wrapper"
            else -> "Imported, but not on the official dictation path"
        }
    }
}
