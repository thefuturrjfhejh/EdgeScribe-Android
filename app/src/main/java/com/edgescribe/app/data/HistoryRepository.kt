package com.edgescribe.app.data

import android.content.Context
import com.edgescribe.app.model.TranscriptEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class HistoryRepository(context: Context) {
    private val historyFile = File(context.filesDir, "transcript-history.json")
    private val _history = MutableStateFlow(load())
    val history: StateFlow<List<TranscriptEntry>> = _history

    suspend fun addTranscript(
        text: String,
        modelName: String,
        sourceLabel: String
    ) = withContext(Dispatchers.IO) {
        val entry = TranscriptEntry(
            id = UUID.randomUUID().toString(),
            text = text,
            createdAt = System.currentTimeMillis(),
            modelName = modelName,
            sourceLabel = sourceLabel
        )
        val next = listOf(entry) + _history.value
        persist(next)
        _history.value = next
    }

    private fun load(): List<TranscriptEntry> {
        if (!historyFile.exists()) return emptyList()
        return runCatching {
            val array = JSONArray(historyFile.readText())
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        TranscriptEntry(
                            id = item.getString("id"),
                            text = item.getString("text"),
                            createdAt = item.getLong("createdAt"),
                            modelName = item.optString("modelName", "Unknown model"),
                            sourceLabel = item.optString("sourceLabel", "Whiteboard")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persist(entries: List<TranscriptEntry>) {
        historyFile.parentFile?.mkdirs()
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("text", entry.text)
                    .put("createdAt", entry.createdAt)
                    .put("modelName", entry.modelName)
                    .put("sourceLabel", entry.sourceLabel)
            )
        }
        historyFile.writeText(array.toString())
    }
}

