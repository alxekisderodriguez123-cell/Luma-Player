package com.xanderai.lumaplayer.studio.data

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.VideoItem
import com.xanderai.lumaplayer.studio.model.StudioAudioTrackItem
import com.xanderai.lumaplayer.studio.model.StudioClip
import com.xanderai.lumaplayer.studio.model.StudioExportConfig
import com.xanderai.lumaplayer.studio.model.StudioExportFps
import com.xanderai.lumaplayer.studio.model.StudioExportQuality
import com.xanderai.lumaplayer.studio.model.StudioExportResolution
import com.xanderai.lumaplayer.studio.model.StudioFilterPreset
import com.xanderai.lumaplayer.studio.model.StudioMissingSources
import com.xanderai.lumaplayer.studio.model.StudioProject
import com.xanderai.lumaplayer.studio.model.StudioVisualAdjustments
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class StudioProjectRepository(private val context: Context) {

    private val mutex = Mutex()
    private val storageDir = File(context.filesDir, "aureo_studio")
    private val projectsFile = File(storageDir, "projects.json")

    private val _projects = MutableStateFlow<List<StudioProject>>(emptyList())
    val projects: StateFlow<List<StudioProject>> = _projects.asStateFlow()

    init {
        _projects.value = loadProjectsFromDisk()
    }

    fun newId(): String = UUID.randomUUID().toString()

    suspend fun getProject(projectId: String): StudioProject? {
        return mutex.withLock {
            _projects.value.firstOrNull { it.id == projectId }
        }
    }

    suspend fun createProjectFromVideo(video: VideoItem): StudioProject = withContext(Dispatchers.IO) {
        val clip = buildClipFromVideoItem(video)
        val now = System.currentTimeMillis()
        val projectName = video.title.ifBlank { defaultProjectName(now) }
        val project = StudioProject(
            id = newId(),
            name = projectName,
            createdAtMs = now,
            updatedAtMs = now,
            clips = listOf(clip)
        )
        saveProject(project)
        project
    }

    suspend fun createEmptyProject(name: String? = null): StudioProject {
        val now = System.currentTimeMillis()
        val project = StudioProject(
            id = newId(),
            name = name?.trim()?.takeIf { it.isNotEmpty() } ?: defaultProjectName(now),
            createdAtMs = now,
            updatedAtMs = now,
            clips = emptyList()
        )
        saveProject(project)
        return project
    }

    suspend fun buildClipFromVideoItem(video: VideoItem): StudioClip = withContext(Dispatchers.IO) {
        val probed = probeVideoUri(
            uri = video.contentUri,
            fallbackTitle = video.title,
            fallbackDurationMs = video.durationMs,
            fallbackW = video.width,
            fallbackH = video.height
        )
        StudioClip(
            id = newId(),
            sourceUri = video.contentUri.toString(),
            sourceMediaId = video.id,
            title = video.title.ifBlank { probed.title },
            sourceDurationMs = probed.durationMs.coerceAtLeast(1000L),
            trimStartMs = 0L,
            trimEndMs = probed.durationMs.coerceAtLeast(1000L),
            width = probed.width,
            height = probed.height,
            rotationDeg = probed.rotationDeg
        )
    }

    suspend fun buildClipFromUri(uri: Uri): StudioClip? = withContext(Dispatchers.IO) {
        takePersistablePermissionQuietly(uri)
        if (!isUriReadable(uri.toString())) return@withContext null
        val probed = probeVideoUri(uri, fallbackTitle = null, fallbackDurationMs = null, fallbackW = null, fallbackH = null)
        if (probed.durationMs <= 0L) return@withContext null
        StudioClip(
            id = newId(),
            sourceUri = uri.toString(),
            sourceMediaId = null,
            title = probed.title,
            sourceDurationMs = probed.durationMs,
            trimStartMs = 0L,
            trimEndMs = probed.durationMs,
            width = probed.width,
            height = probed.height,
            rotationDeg = probed.rotationDeg
        )
    }

    fun buildAudioItemFromTrack(track: AudioTrack): StudioAudioTrackItem {
        val dur = track.durationMs.coerceAtLeast(1000L)
        return StudioAudioTrackItem(
            id = newId(),
            sourceUri = track.contentUri.toString(),
            sourceTrackId = track.id,
            title = track.title.ifBlank { "Audio sin título" },
            artist = track.artist,
            sourceDurationMs = dur,
            trimStartMs = 0L,
            trimEndMs = dur,
            timelineOffsetMs = 0L,
            volume = 0.78f,
            muted = false
        )
    }

    suspend fun buildAudioItemFromUri(uri: Uri): StudioAudioTrackItem? = withContext(Dispatchers.IO) {
        takePersistablePermissionQuietly(uri)
        if (!isUriReadable(uri.toString())) return@withContext null
        val retriever = MediaMetadataRetriever()
        var duration = 10_000L
        var title = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Audio"
        var artist = ""
        try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.takeIf { it > 0L }?.let { duration = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.takeIf { it.isNotBlank() }?.let { title = it }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.takeIf { it.isNotBlank() }?.let { artist = it }
        } catch (_: Throwable) {
        } finally {
            runCatching { retriever.release() }
        }
        StudioAudioTrackItem(
            id = newId(),
            sourceUri = uri.toString(),
            sourceTrackId = null,
            title = title.ifBlank { "Audio externo" },
            artist = artist,
            sourceDurationMs = duration.coerceAtLeast(1000L),
            trimStartMs = 0L,
            trimEndMs = duration.coerceAtLeast(1000L),
            timelineOffsetMs = 0L,
            volume = 0.78f,
            muted = false
        )
    }

    suspend fun saveProject(project: StudioProject) {
        val stamped = project.copy(updatedAtMs = System.currentTimeMillis())
        mutex.withLock {
            val current = _projects.value.toMutableList()
            val idx = current.indexOfFirst { it.id == stamped.id }
            if (idx >= 0) {
                current[idx] = stamped
            } else {
                current.add(0, stamped)
            }
            val sorted = current.sortedByDescending { it.updatedAtMs }
            _projects.value = sorted
            withContext(Dispatchers.IO) {
                writeProjectsToDisk(sorted)
            }
        }
    }

    suspend fun renameProject(projectId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        mutex.withLock {
            val current = _projects.value.toMutableList()
            val idx = current.indexOfFirst { it.id == projectId }
            if (idx >= 0) {
                current[idx] = current[idx].copy(
                    name = trimmed,
                    updatedAtMs = System.currentTimeMillis()
                )
                val sorted = current.sortedByDescending { it.updatedAtMs }
                _projects.value = sorted
                withContext(Dispatchers.IO) {
                    writeProjectsToDisk(sorted)
                }
            }
        }
    }

    /**
     * Deletes ONLY the Aureo Video Studio project metadata entry. Never touches media files on disk.
     */
    suspend fun deleteProject(projectId: String) {
        mutex.withLock {
            val updated = _projects.value.filterNot { it.id == projectId }
            _projects.value = updated
            withContext(Dispatchers.IO) {
                writeProjectsToDisk(updated)
            }
        }
    }

    suspend fun validateProjectSources(project: StudioProject): StudioMissingSources = withContext(Dispatchers.IO) {
        val missingClips = project.clips
            .filter { !isUriReadable(it.sourceUri) }
            .mapTo(mutableSetOf()) { it.id }
        val missingAudio = project.audioTrack != null && !isUriReadable(project.audioTrack.sourceUri)
        StudioMissingSources(missingClipIds = missingClips, missingAudio = missingAudio)
    }

    fun isUriReadable(uriString: String): Boolean {
        if (uriString.isBlank()) return false
        return runCatching {
            val uri = Uri.parse(uriString)
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
        }.getOrElse {
            runCatching {
                val uri = Uri.parse(uriString)
                context.contentResolver.openInputStream(uri)?.use { true } ?: false
            }.getOrDefault(false)
        }
    }

    private fun takePersistablePermissionQuietly(uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    private data class ProbedVideoMeta(
        val title: String,
        val durationMs: Long,
        val width: Int,
        val height: Int,
        val rotationDeg: Int
    )

    private fun probeVideoUri(
        uri: Uri,
        fallbackTitle: String?,
        fallbackDurationMs: Long?,
        fallbackW: Int?,
        fallbackH: Int?
    ): ProbedVideoMeta {
        val retriever = MediaMetadataRetriever()
        var duration = fallbackDurationMs ?: 0L
        var width = fallbackW ?: 1280
        var height = fallbackH ?: 720
        var rotation = 0
        var title = fallbackTitle.orEmpty()
        try {
            retriever.setDataSource(context, uri)
            val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val wStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val hStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            val rotStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
            val metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            durStr?.toLongOrNull()?.takeIf { it > 0L }?.let { duration = it }
            wStr?.toIntOrNull()?.takeIf { it > 0 }?.let { width = it }
            hStr?.toIntOrNull()?.takeIf { it > 0 }?.let { height = it }
            rotStr?.toIntOrNull()?.let { rotation = ((it % 360) + 360) % 360 }
            if (title.isBlank()) {
                title = metaTitle?.takeIf { it.isNotBlank() }
                    ?: uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
                    ?: "Clip de vídeo"
            }
        } catch (_: Throwable) {
            if (title.isBlank()) {
                title = uri.lastPathSegment?.substringAfterLast('/') ?: "Clip de vídeo"
            }
        } finally {
            runCatching { retriever.release() }
        }
        return ProbedVideoMeta(
            title = title.ifBlank { "Clip de vídeo" },
            durationMs = duration.coerceAtLeast(500L),
            width = width.coerceAtLeast(16),
            height = height.coerceAtLeast(16),
            rotationDeg = rotation
        )
    }

    private fun defaultProjectName(nowMs: Long): String {
        val stamp = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(nowMs))
        return "Proyecto $stamp"
    }

    private fun loadProjectsFromDisk(): List<StudioProject> {
        if (!projectsFile.exists()) return emptyList()
        return runCatching {
            val raw = projectsFile.readText(Charsets.UTF_8)
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    parseProject(arr.optJSONObject(i))?.let(::add)
                }
            }.sortedByDescending { it.updatedAtMs }
        }.getOrDefault(emptyList())
    }

    private fun writeProjectsToDisk(list: List<StudioProject>) {
        runCatching {
            if (!storageDir.exists()) storageDir.mkdirs()
            val arr = JSONArray()
            list.forEach { arr.put(serializeProject(it)) }
            val temp = File(storageDir, "projects.json.tmp")
            temp.writeText(arr.toString(), Charsets.UTF_8)
            if (!temp.renameTo(projectsFile)) {
                projectsFile.writeText(arr.toString(), Charsets.UTF_8)
                temp.delete()
            }
        }
    }

    private fun serializeProject(p: StudioProject): JSONObject {
        val clipsArr = JSONArray()
        p.clips.forEach { c ->
            clipsArr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("sourceUri", c.sourceUri)
                    if (c.sourceMediaId != null) put("sourceMediaId", c.sourceMediaId)
                    put("title", c.title)
                    put("sourceDurationMs", c.sourceDurationMs)
                    put("trimStartMs", c.trimStartMs)
                    put("trimEndMs", c.trimEndMs)
                    put("speed", c.speed.toDouble())
                    put("originalVolume", c.originalVolume.toDouble())
                    put("originalMuted", c.originalMuted)
                    put("width", c.width)
                    put("height", c.height)
                    put("rotationDeg", c.rotationDeg)
                }
            )
        }
        val audioJson = p.audioTrack?.let { a ->
            JSONObject().apply {
                put("id", a.id)
                put("sourceUri", a.sourceUri)
                if (a.sourceTrackId != null) put("sourceTrackId", a.sourceTrackId)
                put("title", a.title)
                put("artist", a.artist)
                put("sourceDurationMs", a.sourceDurationMs)
                put("trimStartMs", a.trimStartMs)
                put("trimEndMs", a.trimEndMs)
                put("timelineOffsetMs", a.timelineOffsetMs)
                put("volume", a.volume.toDouble())
                put("muted", a.muted)
            }
        }
        val adjJson = JSONObject().apply {
            put("brightness", p.adjustments.brightness.toDouble())
            put("contrast", p.adjustments.contrast.toDouble())
            put("saturation", p.adjustments.saturation.toDouble())
            put("temperature", p.adjustments.temperature.toDouble())
            put("filter", p.adjustments.filter.name)
        }
        val expJson = JSONObject().apply {
            put("resolution", p.exportConfig.resolution.name)
            put("fps", p.exportConfig.fps.name)
            put("quality", p.exportConfig.quality.name)
            put("matchSourceOrientation", p.exportConfig.matchSourceOrientation)
        }
        return JSONObject().apply {
            put("id", p.id)
            put("name", p.name)
            put("createdAtMs", p.createdAtMs)
            put("updatedAtMs", p.updatedAtMs)
            put("clips", clipsArr)
            if (audioJson != null) put("audioTrack", audioJson)
            put("adjustments", adjJson)
            put("exportConfig", expJson)
        }
    }

    private fun parseProject(obj: JSONObject?): StudioProject? {
        if (obj == null) return null
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: return null
        val name = obj.optString("name", "Proyecto Aureo")
        val createdAt = obj.optLong("createdAtMs", System.currentTimeMillis())
        val updatedAt = obj.optLong("updatedAtMs", createdAt)

        val clips = mutableListOf<StudioClip>()
        val clipsArr = obj.optJSONArray("clips") ?: JSONArray()
        for (i in 0 until clipsArr.length()) {
            val c = clipsArr.optJSONObject(i) ?: continue
            val cid = c.optString("id").takeIf { it.isNotBlank() } ?: continue
            val src = c.optString("sourceUri").takeIf { it.isNotBlank() } ?: continue
            val srcDur = c.optLong("sourceDurationMs", 5000L).coerceAtLeast(500L)
            clips.add(
                StudioClip(
                    id = cid,
                    sourceUri = src,
                    sourceMediaId = if (c.has("sourceMediaId")) c.optLong("sourceMediaId") else null,
                    title = c.optString("title", "Clip"),
                    sourceDurationMs = srcDur,
                    trimStartMs = c.optLong("trimStartMs", 0L),
                    trimEndMs = c.optLong("trimEndMs", srcDur),
                    speed = c.optDouble("speed", 1.0).toFloat(),
                    originalVolume = c.optDouble("originalVolume", 1.0).toFloat(),
                    originalMuted = c.optBoolean("originalMuted", false),
                    width = c.optInt("width", 1280),
                    height = c.optInt("height", 720),
                    rotationDeg = c.optInt("rotationDeg", 0)
                )
            )
        }

        val audioObj = obj.optJSONObject("audioTrack")
        val audioTrack = if (audioObj != null) {
            val aid = audioObj.optString("id").takeIf { it.isNotBlank() }
            val aUri = audioObj.optString("sourceUri").takeIf { it.isNotBlank() }
            if (aid != null && aUri != null) {
                val srcDur = audioObj.optLong("sourceDurationMs", 10_000L).coerceAtLeast(500L)
                StudioAudioTrackItem(
                    id = aid,
                    sourceUri = aUri,
                    sourceTrackId = if (audioObj.has("sourceTrackId")) audioObj.optLong("sourceTrackId") else null,
                    title = audioObj.optString("title", "Música"),
                    artist = audioObj.optString("artist", ""),
                    sourceDurationMs = srcDur,
                    trimStartMs = audioObj.optLong("trimStartMs", 0L),
                    trimEndMs = audioObj.optLong("trimEndMs", srcDur),
                    timelineOffsetMs = audioObj.optLong("timelineOffsetMs", 0L),
                    volume = audioObj.optDouble("volume", 0.8).toFloat(),
                    muted = audioObj.optBoolean("muted", false)
                )
            } else null
        } else null

        val adjObj = obj.optJSONObject("adjustments")
        val adjustments = if (adjObj != null) {
            val filterName = adjObj.optString("filter", StudioFilterPreset.NONE.name)
            val filter = StudioFilterPreset.entries.firstOrNull { it.name == filterName } ?: StudioFilterPreset.NONE
            StudioVisualAdjustments(
                brightness = adjObj.optDouble("brightness", 0.0).toFloat(),
                contrast = adjObj.optDouble("contrast", 1.0).toFloat(),
                saturation = adjObj.optDouble("saturation", 1.0).toFloat(),
                temperature = adjObj.optDouble("temperature", 0.0).toFloat(),
                filter = filter
            )
        } else StudioVisualAdjustments.DEFAULT

        val expObj = obj.optJSONObject("exportConfig")
        val exportConfig = if (expObj != null) {
            val res = StudioExportResolution.entries.firstOrNull { it.name == expObj.optString("resolution") }
                ?: StudioExportResolution.HD_720P
            val fps = StudioExportFps.entries.firstOrNull { it.name == expObj.optString("fps") }
                ?: StudioExportFps.FPS_30
            val qual = StudioExportQuality.entries.firstOrNull { it.name == expObj.optString("quality") }
                ?: StudioExportQuality.MOBILE_BALANCED
            StudioExportConfig(
                resolution = res,
                fps = fps,
                quality = qual,
                matchSourceOrientation = expObj.optBoolean("matchSourceOrientation", true)
            )
        } else StudioExportConfig()

        return StudioProject(
            id = id,
            name = name,
            createdAtMs = createdAt,
            updatedAtMs = updatedAt,
            clips = clips,
            audioTrack = audioTrack,
            adjustments = adjustments,
            exportConfig = exportConfig
        )
    }
}
