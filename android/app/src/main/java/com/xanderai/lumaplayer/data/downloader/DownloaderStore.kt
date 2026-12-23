package com.xanderai.lumaplayer.data.downloader

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class DownloaderStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    @Volatile
    private var lastSavedJson: String? = null

    fun loadStorageConfig(): DownloadStorageConfig {
        val uri = prefs.getString(KEY_TREE_URI, null)?.takeIf { it.isNotBlank() }
        val label = prefs.getString(KEY_TREE_LABEL, null)?.takeIf { it.isNotBlank() }
            ?: "Almacenamiento Aureo (Music / Movies)"
        return DownloadStorageConfig(customTreeUri = uri, displayLabel = label)
    }

    fun saveStorageConfig(config: DownloadStorageConfig) {
        prefs.edit()
            .putString(KEY_TREE_URI, config.customTreeUri)
            .putString(KEY_TREE_LABEL, config.displayLabel)
            .apply()
    }

    fun loadTasks(): List<DownloadTaskRecord> {
        val raw = prefs.getString(KEY_TASKS_JSON, null) ?: return emptyList()
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val out = ArrayList<DownloadTaskRecord>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val platform = runCatching {
                DownloadPlatform.valueOf(obj.optString("platform", DownloadPlatform.DIRECT_MEDIA.name))
            }.getOrDefault(DownloadPlatform.DIRECT_MEDIA)
            val format = runCatching {
                DownloadFormat.valueOf(obj.optString("format", DownloadFormat.MP3.name))
            }.getOrDefault(DownloadFormat.MP3)
            val rawStatus = runCatching {
                DownloadTaskStatus.valueOf(obj.optString("status", DownloadTaskStatus.FAILED.name))
            }.getOrDefault(DownloadTaskStatus.FAILED)

            // Mark any task interrupted by process termination cleanly as FAILED
            val safeStatus = if (rawStatus == DownloadTaskStatus.DOWNLOADING ||
                rawStatus == DownloadTaskStatus.QUEUED ||
                rawStatus == DownloadTaskStatus.SAVING
            ) {
                DownloadTaskStatus.FAILED
            } else {
                rawStatus
            }
            val safeError = if (safeStatus == DownloadTaskStatus.FAILED && rawStatus != DownloadTaskStatus.FAILED) {
                "La descarga se interrumpió antes de completarse."
            } else {
                obj.optString("errorMessage", "").takeIf { it.isNotBlank() }
            }

            out.add(
                DownloadTaskRecord(
                    id = obj.optString("id"),
                    sourceUrl = obj.optString("sourceUrl"),
                    platform = platform,
                    title = obj.optString("title", "Archivo multimedia"),
                    author = obj.optString("author", ""),
                    thumbnailUrl = obj.optString("thumbnailUrl", ""),
                    format = format,
                    qualityLabel = obj.optString("qualityLabel", format.label),
                    fileName = obj.optString("fileName", ""),
                    savedUri = obj.optString("savedUri", "").takeIf { it.isNotBlank() },
                    savedPath = obj.optString("savedPath", "").takeIf { it.isNotBlank() },
                    storageLabel = obj.optString("storageLabel", ""),
                    bytesDownloaded = obj.optLong("bytesDownloaded", 0L),
                    totalBytes = obj.optLong("totalBytes", -1L),
                    status = safeStatus,
                    errorMessage = safeError,
                    importedToLibrary = obj.optBoolean("importedToLibrary", false),
                    createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
                    updatedAtMs = obj.optLong("updatedAtMs", System.currentTimeMillis())
                )
            )
        }
        return out.sortedByDescending { it.updatedAtMs }
    }

    fun saveTasks(tasks: List<DownloadTaskRecord>) {
        val arr = JSONArray()
        tasks.take(MAX_PERSISTED_TASKS).forEach { t ->
            val obj = JSONObject().apply {
                put("id", t.id)
                put("sourceUrl", t.sourceUrl)
                put("platform", t.platform.name)
                put("title", t.title)
                put("author", t.author)
                put("thumbnailUrl", t.thumbnailUrl)
                put("format", t.format.name)
                put("qualityLabel", t.qualityLabel)
                put("fileName", t.fileName)
                put("savedUri", t.savedUri.orEmpty())
                put("savedPath", t.savedPath.orEmpty())
                put("storageLabel", t.storageLabel)
                put("bytesDownloaded", t.bytesDownloaded)
                put("totalBytes", t.totalBytes)
                put("status", t.status.name)
                put("errorMessage", t.errorMessage.orEmpty())
                put("importedToLibrary", t.importedToLibrary)
                put("createdAtMs", t.createdAtMs)
                put("updatedAtMs", t.updatedAtMs)
            }
            arr.put(obj)
        }
        val serialized = arr.toString()
        if (serialized == lastSavedJson) return
        lastSavedJson = serialized
        prefs.edit().putString(KEY_TASKS_JSON, serialized).apply()
    }

    private companion object {
        const val PREFS_NAME = "aureo_downloader_store"
        const val KEY_TASKS_JSON = "tasks_json"
        const val KEY_TREE_URI = "storage_tree_uri"
        const val KEY_TREE_LABEL = "storage_tree_label"
        const val MAX_PERSISTED_TASKS = 80
    }
}
