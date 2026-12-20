package com.xanderai.lumaplayer.data.preferences

import android.content.Context
import android.net.Uri
import com.xanderai.lumaplayer.data.model.VideoGestureAction
import com.xanderai.lumaplayer.data.model.VideoGestureConfig
import com.xanderai.lumaplayer.data.model.VideoItem
import org.json.JSONObject

data class SavedExternalSubtitle(
    val uri: Uri,
    val displayName: String,
    val mimeType: String
)

/**
 * Lightweight local persistence for per-video playback recovery, subtitle sync/URI,
 * and configurable video gesture mappings. Kept separate from backup snapshots so
 * device-local video files and positions never interfere with unrelated settings.
 */
object VideoPlaybackStore {

    private const val PREFS_NAME = "aureo_video_playback"
    private const val KEY_POSITIONS = "video_positions_json"
    private const val KEY_SUB_OFFSETS = "video_sub_offsets_json"
    private const val KEY_SUB_URIS = "video_sub_uris_json"
    private const val KEY_GESTURES = "video_gesture_config_json"
    private const val MAX_TRACKED_VIDEOS = 180
    private const val MIN_RESUME_MS = 3_000L
    private const val MAX_RESUME_RATIO = 0.95

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun videoKey(videoId: Long): String = "v_$videoId"

    fun saveVideoPosition(
        context: Context,
        videoId: Long,
        positionMs: Long,
        durationMs: Long,
        sizeBytes: Long = -1L,
        filePath: String = ""
    ) {
        if (videoId <= 0L || durationMs <= 0L) return
        val shouldClear = positionMs < MIN_RESUME_MS || positionMs >= (durationMs * MAX_RESUME_RATIO).toLong()
        if (shouldClear) {
            clearVideoPosition(context, videoId)
            return
        }
        val p = prefs(context)
        val root = runCatching {
            JSONObject(p.getString(KEY_POSITIONS, "{}") ?: "{}")
        }.getOrDefault(JSONObject())

        val entry = JSONObject().apply {
            put("pos", positionMs.coerceAtLeast(0L))
            put("dur", durationMs.coerceAtLeast(0L))
            put("size", sizeBytes)
            put("path", filePath)
            put("updated", System.currentTimeMillis())
        }
        root.put(videoKey(videoId), entry)
        trimOldEntries(root, MAX_TRACKED_VIDEOS)
        p.edit().putString(KEY_POSITIONS, root.toString()).apply()
    }

    fun getResumePosition(context: Context, video: VideoItem): Long {
        val p = prefs(context)
        val root = runCatching {
            JSONObject(p.getString(KEY_POSITIONS, "{}") ?: "{}")
        }.getOrNull() ?: return 0L
        val entry = root.optJSONObject(videoKey(video.id)) ?: return 0L
        val savedSize = entry.optLong("size", -1L)
        val savedPath = entry.optString("path", "")
        if (savedSize >= 0L && video.sizeBytes >= 0L && savedSize != video.sizeBytes) {
            clearVideoPosition(context, video.id)
            return 0L
        }
        if (savedPath.isNotBlank() && video.filePath.isNotBlank() && savedPath != video.filePath) {
            clearVideoPosition(context, video.id)
            return 0L
        }
        val savedPos = entry.optLong("pos", 0L)
        val savedDur = entry.optLong("dur", video.durationMs)
        val effectiveDur = video.durationMs.takeIf { it > 0L } ?: savedDur
        if (effectiveDur <= 0L) return 0L
        return if (savedPos in MIN_RESUME_MS..(effectiveDur * MAX_RESUME_RATIO).toLong()) {
            savedPos
        } else {
            0L
        }
    }

    fun clearVideoPosition(context: Context, videoId: Long) {
        if (videoId <= 0L) return
        val p = prefs(context)
        val root = runCatching {
            JSONObject(p.getString(KEY_POSITIONS, "{}") ?: "{}")
        }.getOrNull() ?: return
        val key = videoKey(videoId)
        if (root.has(key)) {
            root.remove(key)
            p.edit().putString(KEY_POSITIONS, root.toString()).apply()
        }
    }

    fun getSubtitleOffsetMs(context: Context, videoId: Long): Long {
        if (videoId <= 0L) return 0L
        val p = prefs(context)
        val root = runCatching {
            JSONObject(p.getString(KEY_SUB_OFFSETS, "{}") ?: "{}")
        }.getOrNull() ?: return 0L
        return root.optLong(videoKey(videoId), 0L).coerceIn(-30_000L, 30_000L)
    }

    fun saveSubtitleOffsetMs(context: Context, videoId: Long, offsetMs: Long) {
        if (videoId <= 0L) return
        val p = prefs(context)
        val root = runCatching {
            JSONObject(p.getString(KEY_SUB_OFFSETS, "{}") ?: "{}")
        }.getOrDefault(JSONObject())
        val key = videoKey(videoId)
        if (offsetMs == 0L) {
            root.remove(key)
        } else {
            root.put(key, offsetMs.coerceIn(-30_000L, 30_000L))
        }
        p.edit().putString(KEY_SUB_OFFSETS, root.toString()).apply()
    }

    fun getExternalSubtitle(context: Context, videoId: Long): SavedExternalSubtitle? {
        if (videoId <= 0L) return null
        val p = prefs(context)
        val root = runCatching {
            JSONObject(p.getString(KEY_SUB_URIS, "{}") ?: "{}")
        }.getOrNull() ?: return null
        val entry = root.optJSONObject(videoKey(videoId)) ?: return null
        val uriStr = entry.optString("uri", "")
        if (uriStr.isBlank()) return null
        return SavedExternalSubtitle(
            uri = Uri.parse(uriStr),
            displayName = entry.optString("name", "Subtítulo externo"),
            mimeType = entry.optString("mime", "application/x-subrip")
        )
    }

    fun saveExternalSubtitle(
        context: Context,
        videoId: Long,
        subtitle: SavedExternalSubtitle?
    ) {
        if (videoId <= 0L) return
        val p = prefs(context)
        val root = runCatching {
            JSONObject(p.getString(KEY_SUB_URIS, "{}") ?: "{}")
        }.getOrDefault(JSONObject())
        val key = videoKey(videoId)
        if (subtitle == null) {
            root.remove(key)
        } else {
            root.put(
                key,
                JSONObject().apply {
                    put("uri", subtitle.uri.toString())
                    put("name", subtitle.displayName)
                    put("mime", subtitle.mimeType)
                    put("updated", System.currentTimeMillis())
                }
            )
            trimOldEntries(root, MAX_TRACKED_VIDEOS)
        }
        p.edit().putString(KEY_SUB_URIS, root.toString()).apply()
    }

    fun getGestureConfig(context: Context): VideoGestureConfig {
        val raw = prefs(context).getString(KEY_GESTURES, null) ?: return VideoGestureConfig()
        val obj = runCatching { JSONObject(raw) }.getOrNull() ?: return VideoGestureConfig()
        return VideoGestureConfig(
            leftVertical = parseAction(obj.optString("leftVertical"), VideoGestureAction.BRIGHTNESS),
            rightVertical = parseAction(obj.optString("rightVertical"), VideoGestureAction.VOLUME),
            horizontalSwipe = parseAction(obj.optString("horizontalSwipe"), VideoGestureAction.SEEK_SCRUB),
            doubleTapLeft = parseAction(obj.optString("doubleTapLeft"), VideoGestureAction.SEEK_BACK_10),
            doubleTapRight = parseAction(obj.optString("doubleTapRight"), VideoGestureAction.SEEK_FWD_10),
            doubleTapCenter = parseAction(obj.optString("doubleTapCenter"), VideoGestureAction.TOGGLE_PLAY_PAUSE)
        )
    }

    fun saveGestureConfig(context: Context, config: VideoGestureConfig) {
        val obj = JSONObject().apply {
            put("leftVertical", config.leftVertical.name)
            put("rightVertical", config.rightVertical.name)
            put("horizontalSwipe", config.horizontalSwipe.name)
            put("doubleTapLeft", config.doubleTapLeft.name)
            put("doubleTapRight", config.doubleTapRight.name)
            put("doubleTapCenter", config.doubleTapCenter.name)
        }
        prefs(context).edit().putString(KEY_GESTURES, obj.toString()).apply()
    }

    private fun parseAction(name: String, fallback: VideoGestureAction): VideoGestureAction {
        return runCatching { VideoGestureAction.valueOf(name) }.getOrDefault(fallback)
    }

    private fun trimOldEntries(root: JSONObject, maxEntries: Int) {
        if (root.length() <= maxEntries) return
        val items = mutableListOf<Pair<String, Long>>()
        val keys = root.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val updated = root.optJSONObject(k)?.optLong("updated", 0L) ?: 0L
            items.add(k to updated)
        }
        items.sortBy { it.second }
        val toRemove = items.size - maxEntries
        for (i in 0 until toRemove) {
            root.remove(items[i].first)
        }
    }
}
