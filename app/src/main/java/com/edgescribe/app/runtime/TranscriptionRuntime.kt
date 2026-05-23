package com.edgescribe.app.runtime

import com.edgescribe.app.model.ImportedModel
import com.edgescribe.app.model.UserSettings
import java.io.File

data class TranscriptionRequest(
    val audioFile: File,
    val model: ImportedModel,
    val settings: UserSettings
)

sealed interface TranscriptionResult {
    data class Success(val text: String, val sourceLabel: String) : TranscriptionResult
    data class Failure(val message: String) : TranscriptionResult
}

interface TranscriptionRuntime {
    suspend fun transcribe(request: TranscriptionRequest): TranscriptionResult
}

