package com.edgescribe.app.runtime

import com.edgescribe.app.model.ImportedModel
import com.edgescribe.app.model.ModelFormat
import com.edgescribe.app.model.PermissionSnapshot
import com.edgescribe.app.model.RuntimeFamily
import com.edgescribe.app.model.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfficialRuntimeSupportTest {

    @Test
    fun `task bundles are allowed for in-app dictation`() {
        assertTrue(OfficialRuntimeSupport.canRunInAppDictation(model("Gemma 3n", ModelFormat.TASK)))
    }

    @Test
    fun `litert bundles are allowed for in-app dictation`() {
        assertTrue(OfficialRuntimeSupport.canRunInAppDictation(model("Gemma 4 2B", ModelFormat.LITERTLM)))
    }

    @Test
    fun `raw tflite packages are not treated as ready dictation bundles`() {
        assertFalse(OfficialRuntimeSupport.canRunInAppDictation(model("Whisper", ModelFormat.TFLITE)))
    }

    @Test
    fun `transcription prompt asks for exact transcript in auto mode`() {
        val prompt = OfficialRuntimeSupport.buildTranscriptionPrompt(UserSettings(selectedLanguage = "Auto"))

        assertTrue(prompt.contains("exact transcript", ignoreCase = true))
        assertTrue(prompt.contains("spoken language", ignoreCase = true))
        assertTrue(prompt.contains("Do not add commentary", ignoreCase = true))
    }

    @Test
    fun `transcription prompt targets chosen language when translation is enabled`() {
        val prompt = OfficialRuntimeSupport.buildTranscriptionPrompt(UserSettings(selectedLanguage = "English"))

        assertTrue(prompt.contains("English", ignoreCase = true))
        assertTrue(prompt.contains("translate the speech into English", ignoreCase = true))
    }

    @Test
    fun `readiness reaches full only when core runtime and optional paste are ready`() {
        val progress = OfficialRuntimeSupport.readinessProgress(
            permissions = PermissionSnapshot(
                microphoneGranted = true,
                overlayGranted = true,
                accessibilityGranted = true
            ),
            selectedModel = model("Gemma 4 2B", ModelFormat.LITERTLM),
            modelFileAvailable = true
        )

        assertEquals(100, progress)
    }

    @Test
    fun `readiness does not count a missing imported model as runnable`() {
        val progress = OfficialRuntimeSupport.readinessProgress(
            permissions = PermissionSnapshot(
                microphoneGranted = true,
                overlayGranted = true,
                accessibilityGranted = false
            ),
            selectedModel = model("Gemma 4 2B", ModelFormat.LITERTLM),
            modelFileAvailable = false
        )

        assertEquals(45, progress)
    }

    @Test
    fun `dictation start blocker reports missing model before recording starts`() {
        val blocker = OfficialRuntimeSupport.dictationStartBlocker(
            permissions = PermissionSnapshot(
                microphoneGranted = true,
                overlayGranted = true,
                accessibilityGranted = false
            ),
            selectedModel = null,
            modelFileAvailable = false
        )

        assertTrue(blocker!!.contains("Import", ignoreCase = true))
    }

    @Test
    fun `dictation start blocker rejects missing selected model file`() {
        val blocker = OfficialRuntimeSupport.dictationStartBlocker(
            permissions = PermissionSnapshot(
                microphoneGranted = true,
                overlayGranted = true,
                accessibilityGranted = false
            ),
            selectedModel = model("Gemma 4 2B", ModelFormat.LITERTLM),
            modelFileAvailable = false
        )

        assertTrue(blocker!!.contains("missing", ignoreCase = true))
    }

    @Test
    fun `dictation start blocker rejects unsupported model format`() {
        val blocker = OfficialRuntimeSupport.dictationStartBlocker(
            permissions = PermissionSnapshot(
                microphoneGranted = true,
                overlayGranted = true,
                accessibilityGranted = false
            ),
            selectedModel = model("Raw TFLite", ModelFormat.TFLITE),
            modelFileAvailable = true
        )

        assertTrue(blocker!!.contains(".task", ignoreCase = true))
    }

    @Test
    fun `dictation start blocker allows runnable selected model`() {
        val blocker = OfficialRuntimeSupport.dictationStartBlocker(
            permissions = PermissionSnapshot(
                microphoneGranted = true,
                overlayGranted = true,
                accessibilityGranted = false
            ),
            selectedModel = model("Gemma 4 2B", ModelFormat.LITERTLM),
            modelFileAvailable = true
        )

        assertEquals(null, blocker)
    }

    private fun model(name: String, format: ModelFormat) = ImportedModel(
        id = "test",
        displayName = name,
        fileName = "$name${format.extension}",
        absolutePath = "C:/models/$name${format.extension}",
        importedAt = 0L,
        format = format,
        runtimeFamily = RuntimeFamily.GOOGLE_AI_EDGE,
        supportsAudioInput = true,
        isOfficialPath = format.isOfficialGooglePath
    )
}
