package com.edgescribe.app.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.edgescribe.app.model.ImportedModel
import com.edgescribe.app.model.ModelFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class ModelRepository(private val context: Context) {
    private val modelRoot = File(context.filesDir, "models")
    private val indexFile = File(modelRoot, "model-index.json")
    private val _models = MutableStateFlow(load())
    val models: StateFlow<List<ImportedModel>> = _models

    suspend fun importModel(uri: Uri): Result<ImportedModel> = withContext(Dispatchers.IO) {
        runCatching {
            modelRoot.mkdirs()
            val originalFileName = queryDisplayName(uri) ?: "edge-model"
            val format = ModelFormat.fromFileName(originalFileName)
            require(format != ModelFormat.UNKNOWN) {
                "Unsupported model package. Import a .task, .litertlm, or .tflite package."
            }

            val id = UUID.randomUUID().toString()
            val cleanedFileName = buildFileName(id, originalFileName)
            val targetFile = File(modelRoot, cleanedFileName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                targetFile.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Could not open model package.")

            val model = ImportedModel(
                id = id,
                displayName = originalFileName.substringBeforeLast('.').replace('_', ' ').trim(),
                fileName = originalFileName,
                absolutePath = targetFile.absolutePath,
                importedAt = System.currentTimeMillis(),
                format = format,
                runtimeFamily = format.runtimeFamily,
                supportsAudioInput = format.supportsAudio,
                isOfficialPath = format.isOfficialGooglePath
            )

            val replacedModels = _models.value.filterNot { it.fileName == originalFileName }
            _models.value
                .filter { it.fileName == originalFileName }
                .forEach { existing -> runCatching { File(existing.absolutePath).delete() } }

            val next = listOf(model) + replacedModels
            persist(next)
            _models.value = next
            model
        }
    }

    fun findById(modelId: String?): ImportedModel? = _models.value.firstOrNull { it.id == modelId }

    suspend fun deleteModel(modelId: String): Result<ImportedModel> = withContext(Dispatchers.IO) {
        runCatching {
            val current = _models.value
            val model = current.firstOrNull { it.id == modelId } ?: error("Model is already gone.")
            runCatching { File(model.absolutePath).delete() }

            val next = current.filterNot { it.id == modelId }
            persist(next)
            _models.value = next
            model
        }
    }

    private fun load(): List<ImportedModel> {
        if (!indexFile.exists()) return emptyList()
        return runCatching {
            val array = JSONArray(indexFile.readText())
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        ImportedModel(
                            id = item.getString("id"),
                            displayName = item.getString("displayName"),
                            fileName = item.getString("fileName"),
                            absolutePath = item.getString("absolutePath"),
                            importedAt = item.getLong("importedAt"),
                            format = ModelFormat.valueOf(item.getString("format")),
                            runtimeFamily = ModelFormat.valueOf(item.getString("format")).runtimeFamily,
                            supportsAudioInput = item.optBoolean("supportsAudioInput", false),
                            isOfficialPath = item.optBoolean("isOfficialPath", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persist(models: List<ImportedModel>) {
        modelRoot.mkdirs()
        val array = JSONArray()
        models.forEach { model ->
            array.put(
                JSONObject()
                    .put("id", model.id)
                    .put("displayName", model.displayName)
                    .put("fileName", model.fileName)
                    .put("absolutePath", model.absolutePath)
                    .put("importedAt", model.importedAt)
                    .put("format", model.format.name)
                    .put("supportsAudioInput", model.supportsAudioInput)
                    .put("isOfficialPath", model.isOfficialPath)
            )
        }
        indexFile.writeText(array.toString())
    }

    private fun queryDisplayName(uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getString(0)
            }
        }
        return null
    }

    private fun buildFileName(id: String, originalFileName: String): String {
        val sanitized = originalFileName
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .take(120)
        return "$id-$sanitized"
    }
}
