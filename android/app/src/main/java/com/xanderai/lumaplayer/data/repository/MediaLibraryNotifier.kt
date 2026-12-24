package com.xanderai.lumaplayer.data.repository

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Size
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.xanderai.lumaplayer.MainActivity
import com.xanderai.lumaplayer.R
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.VideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

class MediaLibraryNotifier(private val context: Context) {

    companion object {
        const val CHANNEL_ID_NEW_MEDIA = "aureo_new_media_channel"
        const val EXTRA_TARGET_TAB = "aureo_extra_target_tab"
        const val TAB_MUSIC = "music"
        const val TAB_VIDEOS = "videos"

        private const val PREFS_NAME = "aureo_media_notifier_prefs"
        private const val KEY_AUDIO_BASELINE_READY = "audio_baseline_ready"
        private const val KEY_VIDEO_BASELINE_READY = "video_baseline_ready"
        private const val KEY_KNOWN_AUDIO_IDS = "known_audio_ids"
        private const val KEY_KNOWN_VIDEO_IDS = "known_video_ids"

        private const val NOTIFICATION_ID_NEW_AUDIO = 4101
        private const val NOTIFICATION_ID_NEW_VIDEO = 4102
        private const val NOTIFICATION_ID_NEW_MIXED = 4103

        private const val MAX_PREVIEW_WIDTH = 512
        private const val MAX_PREVIEW_HEIGHT = 320
    }

    private val lock = Any()
    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID_NEW_MEDIA) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID_NEW_MEDIA,
                context.getString(R.string.notification_new_media_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_new_media_channel_desc)
                setShowBadge(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    suspend fun processScanAndNotifyIfEnabled(
        audioGranted: Boolean,
        videoGranted: Boolean,
        audioTracks: List<AudioTrack>,
        videos: List<VideoItem>,
        notificationsEnabled: Boolean
    ) {
        val addedTracks: List<AudioTrack>
        val addedVideos: List<VideoItem>

        synchronized(lock) {
            val audioBaselineReady = prefs.getBoolean(KEY_AUDIO_BASELINE_READY, false)
            val videoBaselineReady = prefs.getBoolean(KEY_VIDEO_BASELINE_READY, false)
            val prevAudioIds = HashSet(prefs.getStringSet(KEY_KNOWN_AUDIO_IDS, emptySet()).orEmpty())
            val prevVideoIds = HashSet(prefs.getStringSet(KEY_KNOWN_VIDEO_IDS, emptySet()).orEmpty())

            val editor = prefs.edit()

            addedTracks = if (audioGranted || audioTracks.isNotEmpty()) {
                val currentAudioIds = audioTracks.mapTo(HashSet(audioTracks.size)) { it.id.toString() }
                editor.putStringSet(KEY_KNOWN_AUDIO_IDS, currentAudioIds)
                if (!audioBaselineReady) {
                    editor.putBoolean(KEY_AUDIO_BASELINE_READY, true)
                    emptyList()
                } else {
                    audioTracks.filter { it.id.toString() !in prevAudioIds }
                }
            } else {
                emptyList()
            }

            addedVideos = if (videoGranted || videos.isNotEmpty()) {
                val currentVideoIds = videos.mapTo(HashSet(videos.size)) { it.id.toString() }
                editor.putStringSet(KEY_KNOWN_VIDEO_IDS, currentVideoIds)
                if (!videoBaselineReady) {
                    editor.putBoolean(KEY_VIDEO_BASELINE_READY, true)
                    emptyList()
                } else {
                    videos.filter { it.id.toString() !in prevVideoIds }
                }
            } else {
                emptyList()
            }

            editor.apply()
        }

        if (!notificationsEnabled) return
        if (addedTracks.isEmpty() && addedVideos.isEmpty()) return
        if (!canPostNotifications()) return

        ensureChannel()

        when {
            addedTracks.isNotEmpty() && addedVideos.isEmpty() -> {
                val preview = withContext(Dispatchers.IO) {
                    addedTracks.firstNotNullOfOrNull { loadAudioPreviewBitmap(it) } ?: loadFallbackLogoBitmap()
                }
                postNewSongsNotification(addedTracks, preview)
            }
            addedVideos.isNotEmpty() && addedTracks.isEmpty() -> {
                val preview = withContext(Dispatchers.IO) {
                    addedVideos.firstNotNullOfOrNull { loadVideoPreviewBitmap(it) } ?: loadFallbackLogoBitmap()
                }
                postNewVideosNotification(addedVideos, preview)
            }
            else -> {
                val preview = withContext(Dispatchers.IO) {
                    addedTracks.firstNotNullOfOrNull { loadAudioPreviewBitmap(it) }
                        ?: addedVideos.firstNotNullOfOrNull { loadVideoPreviewBitmap(it) }
                        ?: loadFallbackLogoBitmap()
                }
                postMixedNewMediaNotification(addedTracks, addedVideos, preview)
            }
        }
    }

    private fun canPostNotifications(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun postNewSongsNotification(tracks: List<AudioTrack>, previewBitmap: Bitmap?) {
        val count = tracks.size
        val title = if (count == 1) {
            "Nueva canción añadida"
        } else {
            "$count nuevas canciones añadidas"
        }
        val first = tracks.first()
        val contentText = if (count == 1) {
            if (first.artist.isNotBlank()) "${first.title} — ${first.artist}" else first.title
        } else {
            tracks.take(3).joinToString(", ") { it.title }
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_NEW_MEDIA)
            .setSmallIcon(R.drawable.ic_notification_aureo)
            .setContentTitle(title)
            .setContentText(contentText)
            .setSubText("Aureo Player · Música")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setContentIntent(createOpenTabPendingIntent(TAB_MUSIC, NOTIFICATION_ID_NEW_AUDIO))

        if (previewBitmap != null) {
            builder.setLargeIcon(previewBitmap)
        }

        if (count == 1) {
            val summary = buildString {
                if (first.artist.isNotBlank()) append(first.artist)
                if (first.album.isNotBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append(first.album)
                }
                if (isEmpty()) append("Disponible en tu biblioteca de música")
            }
            if (previewBitmap != null) {
                builder.setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(previewBitmap)
                        .bigLargeIcon(null as Bitmap?)
                        .setBigContentTitle(first.title)
                        .setSummaryText(summary)
                )
            } else {
                val detail = if (first.artist.isNotBlank()) "${first.title} — ${first.artist}" else first.title
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(detail))
            }
        } else {
            val inbox = NotificationCompat.InboxStyle()
            tracks.take(5).forEach { track ->
                val line = if (track.artist.isNotBlank()) "${track.title} — ${track.artist}" else track.title
                inbox.addLine(line)
            }
            if (count > 5) {
                inbox.setSummaryText("+${count - 5} canciones más en Aureo Player")
            } else {
                inbox.setSummaryText("Aureo Player · Música")
            }
            builder.setStyle(inbox)
            builder.setNumber(count)
        }

        notifySafely(NOTIFICATION_ID_NEW_AUDIO, builder)
    }

    private fun postNewVideosNotification(videos: List<VideoItem>, previewBitmap: Bitmap?) {
        val count = videos.size
        val title = if (count == 1) {
            "Nuevo vídeo añadido"
        } else {
            "$count nuevos vídeos añadidos"
        }
        val first = videos.first()
        val contentText = if (count == 1) {
            if (first.folderName.isNotBlank()) "${first.title} · Vídeo (${first.folderName})" else "${first.title} · Vídeo"
        } else {
            videos.take(3).joinToString(", ") { it.title }
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_NEW_MEDIA)
            .setSmallIcon(R.drawable.ic_notification_aureo)
            .setContentTitle(title)
            .setContentText(contentText)
            .setSubText("Aureo Player · Vídeos")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setContentIntent(createOpenTabPendingIntent(TAB_VIDEOS, NOTIFICATION_ID_NEW_VIDEO))

        if (previewBitmap != null) {
            builder.setLargeIcon(previewBitmap)
        }

        if (count == 1) {
            val summary = if (first.folderName.isNotBlank()) {
                "Vídeo nuevo · Carpeta ${first.folderName}"
            } else {
                "Vídeo nuevo listo para reproducir"
            }
            if (previewBitmap != null) {
                builder.setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(previewBitmap)
                        .bigLargeIcon(null as Bitmap?)
                        .setBigContentTitle(first.title)
                        .setSummaryText(summary)
                )
            } else {
                builder.setStyle(NotificationCompat.BigTextStyle().bigText("${first.title} · $summary"))
            }
        } else {
            val inbox = NotificationCompat.InboxStyle()
            videos.take(5).forEach { video ->
                val line = if (video.folderName.isNotBlank()) "▶ ${video.title} · ${video.folderName}" else "▶ ${video.title}"
                inbox.addLine(line)
            }
            if (count > 5) {
                inbox.setSummaryText("+${count - 5} vídeos más en Aureo Player")
            } else {
                inbox.setSummaryText("Aureo Player · Vídeos")
            }
            builder.setStyle(inbox)
            builder.setNumber(count)
        }

        notifySafely(NOTIFICATION_ID_NEW_VIDEO, builder)
    }

    private fun postMixedNewMediaNotification(
        tracks: List<AudioTrack>,
        videos: List<VideoItem>,
        previewBitmap: Bitmap?
    ) {
        val songLabel = if (tracks.size == 1) "1 nueva canción" else "${tracks.size} nuevas canciones"
        val videoLabel = if (videos.size == 1) "1 nuevo vídeo" else "${videos.size} nuevos vídeos"
        val summaryLine = "$songLabel y $videoLabel"

        val inbox = NotificationCompat.InboxStyle()
        tracks.take(3).forEach { track ->
            inbox.addLine("♫ ${track.title}${if (track.artist.isNotBlank()) " — ${track.artist}" else ""}")
        }
        videos.take(3).forEach { video ->
            inbox.addLine("▶ ${video.title}")
        }
        inbox.setSummaryText("Biblioteca actualizada en Aureo Player")

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_NEW_MEDIA)
            .setSmallIcon(R.drawable.ic_notification_aureo)
            .setContentTitle("Nuevo contenido en Aureo Player")
            .setContentText(summaryLine)
            .setSubText("Aureo Player")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setStyle(inbox)
            .setNumber(tracks.size + videos.size)
            .setContentIntent(createOpenTabPendingIntent(TAB_MUSIC, NOTIFICATION_ID_NEW_MIXED))

        if (previewBitmap != null) {
            builder.setLargeIcon(previewBitmap)
        }

        notifySafely(NOTIFICATION_ID_NEW_MIXED, builder)
    }

    private fun loadAudioPreviewBitmap(track: AudioTrack): Bitmap? {
        track.albumArtUri?.let { artUri ->
            decodeBoundedBitmapFromUri(artUri, MAX_PREVIEW_WIDTH, MAX_PREVIEW_HEIGHT)?.let { return it }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val loaded = runCatching {
                context.contentResolver.loadThumbnail(
                    track.contentUri,
                    Size(MAX_PREVIEW_WIDTH, MAX_PREVIEW_WIDTH),
                    null
                )
            }.getOrNull()
            if (loaded != null) return scaleBitmapDown(loaded, MAX_PREVIEW_WIDTH, MAX_PREVIEW_WIDTH)
        }
        return extractEmbeddedAudioArt(track.contentUri)
    }

    private fun loadVideoPreviewBitmap(video: VideoItem): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val loaded = runCatching {
                context.contentResolver.loadThumbnail(
                    video.contentUri,
                    Size(MAX_PREVIEW_WIDTH, MAX_PREVIEW_HEIGHT),
                    null
                )
            }.getOrNull()
            if (loaded != null) return scaleBitmapDown(loaded, MAX_PREVIEW_WIDTH, MAX_PREVIEW_HEIGHT)
        }
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, video.contentUri)
            val rawFrame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                retriever.getScaledFrameAtTime(
                    1_000_000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    MAX_PREVIEW_WIDTH,
                    MAX_PREVIEW_HEIGHT
                ) ?: retriever.getScaledFrameAtTime(
                    -1L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    MAX_PREVIEW_WIDTH,
                    MAX_PREVIEW_HEIGHT
                )
            } else {
                retriever.frameAtTime
            }
            rawFrame?.let { scaleBitmapDown(it, MAX_PREVIEW_WIDTH, MAX_PREVIEW_HEIGHT) }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun extractEmbeddedAudioArt(contentUri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, contentUri)
            val bytes = retriever.embeddedPicture ?: return null
            decodeBoundedBitmapFromBytes(bytes, MAX_PREVIEW_WIDTH, MAX_PREVIEW_HEIGHT)
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun decodeBoundedBitmapFromUri(uri: Uri, reqWidth: Int, reqHeight: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, reqWidth, reqHeight)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }?.let { scaleBitmapDown(it, reqWidth, reqHeight) }
        }.getOrNull()
    }

    private fun decodeBoundedBitmapFromBytes(bytes: ByteArray, reqWidth: Int, reqHeight: Int): Bitmap? {
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, reqWidth, reqHeight)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
            ?.let { scaleBitmapDown(it, reqWidth, reqHeight) }
    }

    private fun loadFallbackLogoBitmap(): Bitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            BitmapFactory.decodeResource(context.resources, R.drawable.aureo_logo_official, opts)
        }.getOrNull()
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxW: Int, maxH: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxW && h <= maxH) return bitmap
        val ratio = max(w.toFloat() / maxW.toFloat(), h.toFloat() / maxH.toFloat()).coerceAtLeast(1f)
        val targetW = (w / ratio).toInt().coerceAtLeast(1)
        val targetH = (h / ratio).toInt().coerceAtLeast(1)
        return runCatching {
            Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        }.getOrDefault(bitmap)
    }

    private fun createOpenTabPendingIntent(targetTab: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, targetTab)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun notifySafely(notificationId: Int, builder: NotificationCompat.Builder) {
        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }
}
