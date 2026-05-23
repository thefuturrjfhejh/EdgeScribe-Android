package com.edgescribe.app.runtime

import android.content.Context
import android.util.Log
import com.edgescribe.app.model.ImportedModel
import com.edgescribe.app.model.ModelFormat
import com.edgescribe.app.model.UserSettings
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.LogSeverity
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.Backend as LiteRtBackend
import com.google.mediapipe.tasks.genai.llminference.AudioModelOptions
import com.google.mediapipe.tasks.genai.llminference.GraphOptions
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class RuntimeCoordinator(context: Context) {
    private val appContext = context.applicationContext

    suspend fun transcribe(
        audioFile: File,
        selectedModel: ImportedModel?,
        settings: UserSettings
    ): TranscriptionResult {
        val model = selectedModel ?: return TranscriptionResult.Failure(
            "No model selected yet. Import a .task or .litertlm bundle first."
        )
        val modelFile = File(model.absolutePath)
        if (!modelFile.exists()) {
            return TranscriptionResult.Failure(
                "${model.displayName} is selected, but its local file is missing. Re-import the .task or .litertlm package."
            )
        }
        if (modelFile.length() <= 0L) {
            return TranscriptionResult.Failure(
                "${model.displayName} is selected, but the imported package is empty. Re-import the model from the original download."
            )
        }

        val runtime = when {
            model.format == ModelFormat.LITERTLM -> LiteRtLmRuntime(appContext)
            model.format == ModelFormat.TASK -> MediaPipeTaskRuntime(appContext)
            model.format == ModelFormat.TFLITE -> LiteRtBundleRequiredRuntime()
            model.format == ModelFormat.GGUF || model.format == ModelFormat.GGUP -> AdapterRequiredRuntime()
            else -> UnknownRuntime()
        }

        return runtime.transcribe(
            TranscriptionRequest(
                audioFile = audioFile,
                model = model,
                settings = settings
            )
        )
    }
}

private class LiteRtLmRuntime(
    private val context: Context
) : TranscriptionRuntime {
    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResult = withContext(Dispatchers.IO) {
        runCatching {
            Engine.setNativeMinLogSeverity(LogSeverity.ERROR)
            val cacheDir = File(context.cacheDir, "litertlm-cache").apply { mkdirs() }
            val engineConfig = EngineConfig(
                modelPath = request.model.absolutePath,
                backend = LiteRtBackend.CPU(runtimeThreads()),
                visionBackend = null,
                audioBackend = LiteRtBackend.CPU(runtimeThreads()),
                maxNumTokens = 2_048,
                maxNumImages = null,
                cacheDir = cacheDir.absolutePath
            )
            val samplerConfig = SamplerConfig(
                topK = 1,
                topP = 0.95,
                temperature = 0.1,
                seed = 7
            )

            Log.i(TAG, "Initializing LiteRT-LM engine for ${request.model.displayName}; modelBytes=${File(request.model.absolutePath).length()}; audioBytes=${request.audioFile.length()}")
            Engine(engineConfig).use { engine ->
                engine.initialize()
                Log.i(TAG, "LiteRT-LM engine initialized for ${request.model.displayName}")
                val conversationConfig = ConversationConfig(
                    systemInstruction = Contents.of(OfficialRuntimeSupport.buildTranscriptionPrompt(request.settings)),
                    samplerConfig = samplerConfig
                )
                engine.createConversation(conversationConfig).use { conversation ->
                    val response = conversation.sendMessage(
                        Contents.of(
                            Content.AudioFile(request.audioFile.absolutePath),
                            Content.Text("Transcribe this audio clip now.")
                        )
                    ).extractText().trim()
                    require(response.isNotBlank()) {
                        "The local LiteRT-LM model returned an empty transcript."
                    }
                    TranscriptionResult.Success(
                        text = response,
                        sourceLabel = "On-device LiteRT-LM ${request.model.format.extension}"
                    )
                }
            }
        }.getOrElse { error ->
            Log.e(TAG, "LiteRT-LM transcription failed for ${request.model.displayName}", error)
            TranscriptionResult.Failure(buildLiteRtLmFailure(error, request.model))
        }
    }

    private fun buildLiteRtLmFailure(error: Throwable, model: ImportedModel): String {
        val detail = error.message?.trim()?.takeIf { it.isNotEmpty() }
        return buildString {
            append("${model.displayName} was sent to LiteRT-LM, but the local run did not complete. ")
            append("The selected package must be an audio-capable .litertlm bundle and the phone must have enough memory to initialize it. ")
            append("Runtime detail: ${detail ?: error::class.java.simpleName}")
        }
    }

    private fun runtimeThreads(): Int {
        return (Runtime.getRuntime().availableProcessors() - 1).coerceIn(2, 6)
    }
}

private const val TAG = "EdgeScribeRuntime"

private fun Message.extractText(): String {
    return contents.contents.joinToString(separator = "") { content ->
        when (content) {
            is Content.Text -> content.text
            else -> content.toString()
        }
    }
}

private class MediaPipeTaskRuntime(
    private val context: Context
) : TranscriptionRuntime {
    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResult = withContext(Dispatchers.IO) {
        runCatching {
            val inferenceOptions = LlmInference.LlmInferenceOptions.builder()
                .setModelPath(request.model.absolutePath)
                .setMaxTokens(2_048)
                .setMaxTopK(1)
                .setAudioModelOptions(AudioModelOptions.builder().build())
                .setPreferredBackend(LlmInference.Backend.DEFAULT)
                .build()

            val sessionOptions = LlmInferenceSession.LlmInferenceSessionOptions.builder()
                .setTopK(1)
                .setTopP(0.95f)
                .setTemperature(0.1f)
                .setRandomSeed(7)
                .setGraphOptions(
                    GraphOptions.builder()
                        .setEnableAudioModality(true)
                        .setEnableVisionModality(false)
                        .setIncludeTokenCostCalculator(false)
                        .build()
                )
                .build()

            LlmInference.createFromOptions(context, inferenceOptions).use { llmInference ->
                LlmInferenceSession.createFromOptions(llmInference, sessionOptions).use { session ->
                    session.addQueryChunk(OfficialRuntimeSupport.buildTranscriptionPrompt(request.settings))
                    session.addAudio(request.audioFile.readBytes())
                    val text = session.generateResponse().trim()
                    require(text.isNotBlank()) {
                        "The local model returned an empty transcript."
                    }
                    TranscriptionResult.Success(
                        text = text,
                        sourceLabel = "On-device ${request.model.format.extension} runtime"
                    )
                }
            }
        }.getOrElse { error ->
            TranscriptionResult.Failure(buildFriendlyFailure(error, request.model))
        }
    }

    private fun buildFriendlyFailure(error: Throwable, model: ImportedModel): String {
        val detail = error.message?.trim()?.takeIf { it.isNotEmpty() }
        return buildString {
            append("${model.displayName} was loaded, but the on-device run did not complete. ")
            append("For in-app dictation right now, use an audio-ready .task or .litertlm bundle, ideally a Gemma 3n audio-capable package. ")
            if (detail != null) {
                append("Runtime detail: $detail")
            } else {
                append("The device, package, or audio capability did not match the official local path.")
            }
        }
    }
}

private class LiteRtBundleRequiredRuntime : TranscriptionRuntime {
    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResult {
        return TranscriptionResult.Failure(
            "Raw .tflite files are not ready dictation bundles here yet. Import a .task or .litertlm package for the first stable in-app runtime."
        )
    }
}

private class AdapterRequiredRuntime : TranscriptionRuntime {
    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResult {
        return TranscriptionResult.Failure(
            "This model package was imported, but it is not on the primary official Google AI Edge dictation path. Prefer .task or .litertlm bundles first."
        )
    }
}

private class UnknownRuntime : TranscriptionRuntime {
    override suspend fun transcribe(request: TranscriptionRequest): TranscriptionResult {
        return TranscriptionResult.Failure("Unsupported model format.")
    }
}
