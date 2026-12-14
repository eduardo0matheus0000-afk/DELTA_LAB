package com.deltalab.app.modules.apkanalyzer

import android.content.SharedPreferences
import android.util.Base64
import java.io.IOException

class ApkAnalysisHistory(private val preferences: SharedPreferences) {
    fun load(): List<ApkAnalysisHistoryEntry> {
        val serialized = preferences.getString(KEY_ENTRIES, null).orEmpty()
        if (serialized.isBlank()) return emptyList()
        return serialized.lineSequence().filter(String::isNotBlank).map(::decode).toList()
    }

    fun record(result: ApkAnalysisResult): List<ApkAnalysisHistoryEntry> {
        val entries = (
            listOf(
                ApkAnalysisHistoryEntry(
                    fileName = result.fileName,
                    packageName = result.packageName,
                    versionName = result.versionName,
                    apkSha256 = result.apkSha256,
                    analyzedAtEpochMillis = result.analyzedAtEpochMillis,
                ),
            ) + load()
            ).take(MAX_ENTRIES)
        val saved = preferences.edit()
            .putString(KEY_ENTRIES, entries.joinToString("\n", transform = ::encode))
            .commit()
        if (!saved) throw IOException("Não foi possível salvar o histórico de análises.")
        return entries
    }

    private fun encode(entry: ApkAnalysisHistoryEntry): String = listOf(
        entry.fileName,
        entry.packageName,
        entry.versionName.orEmpty(),
        entry.apkSha256,
        entry.analyzedAtEpochMillis.toString(),
    ).joinToString("|") { value ->
        Base64.encodeToString(value.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun decode(line: String): ApkAnalysisHistoryEntry {
        try {
            val fields = line.split('|')
            require(fields.size == 5)
            val values = fields.map { encoded ->
                String(Base64.decode(encoded, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING), Charsets.UTF_8)
            }
            return ApkAnalysisHistoryEntry(
                fileName = values[0],
                packageName = values[1],
                versionName = values[2].ifBlank { null },
                apkSha256 = values[3],
                analyzedAtEpochMillis = values[4].toLong(),
            )
        } catch (exception: IllegalArgumentException) {
            throw HistoryCorruptionException("O histórico local está inválido; nenhuma entrada foi removida.")
        }
    }

    private companion object {
        const val KEY_ENTRIES = "apk_analysis_history"
        const val MAX_ENTRIES = 20
    }
}

class HistoryCorruptionException(message: String) : IOException(message)
