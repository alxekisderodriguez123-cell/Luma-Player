package com.xanderai.lumaplayer.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.xanderai.lumaplayer.MainActivity
import com.xanderai.lumaplayer.R
import com.xanderai.lumaplayer.playback.LumaMediaService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

class LumaWidgetProvider : AppWidgetProvider() {

    private data class WidgetSnapshot(
        val title: String,
        val subtitle: String,
        val isPlaying: Boolean,
        val artworkUriString: String?,
        val mediaUriString: String?
    )

    companion object {
        const val ACTION_PLAY_PAUSE = "com.xanderai.lumaplayer.WIDGET_PLAY_PAUSE"
        const val ACTION_NEXT = "com.xanderai.lumaplayer.WIDGET_NEXT"
        const val ACTION_PREV = "com.xanderai.lumaplayer.WIDGET_PREV"

        private const val PREFS_NAME = "aureo_widget_state"
        private const val KEY_TITLE = "last_title"
        private const val KEY_SUBTITLE = "last_subtitle"
        private const val KEY_ART_URI = "last_art_uri"
        private const val KEY_MEDIA_URI = "last_media_uri"

        private val latestUpdateToken = AtomicLong(0L)
        private val renderExecutor = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "aureo-widget-renderer").apply {
                isDaemon = true
                priority = Thread.MIN_PRIORITY
            }
        }

        fun updateAllWidgets(
            context: Context,
            title: String,
            subtitle: String,
            isPlaying: Boolean,
            artworkUri: Uri? = null,
            mediaUri: Uri? = null
        ) {
            val appContext = context.applicationContext
            val snapshot = WidgetSnapshot(
                title = title,
                subtitle = subtitle,
                isPlaying = isPlaying,
                artworkUriString = artworkUri?.toString(),
                mediaUriString = mediaUri?.toString()
            )
            persistSnapshotIfRealTrack(appContext, snapshot)

            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, LumaWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val token = latestUpdateToken.incrementAndGet()
            val artKey = WidgetArtworkRenderer.computeArtworkKey(
                snapshot.artworkUriString,
                snapshot.mediaUriString
            )

            var needsAsyncRender = false
            for (appWidgetId in ids) {
                val bucket = resolveBucketForWidget(manager, appWidgetId)
                val cached = WidgetArtworkRenderer.getMemoryCached(artKey, bucket)
                if (cached == null && artKey != null) {
                    needsAsyncRender = true
                }
                val views = buildRemoteViews(
                    context = appContext,
                    bucket = bucket,
                    snapshot = snapshot,
                    artwork = cached
                )
                manager.updateAppWidget(appWidgetId, views)
            }

            if (needsAsyncRender) {
                renderExecutor.execute {
                    renderAndPushAsync(appContext, ids, snapshot, token)
                }
            }
        }

        fun hasPinnedWidgets(context: Context): Boolean {
            val manager = AppWidgetManager.getInstance(context.applicationContext)
            val ids = manager.getAppWidgetIds(ComponentName(context.applicationContext, LumaWidgetProvider::class.java))
            return ids.isNotEmpty()
        }

        /**
         * Lightweight partial update invoked by LumaMediaService (~5 FPS while playing & screen on).
         * Replaces only R.id.widget_waveform_ring without re-sending covers or blurred backdrops.
         */
        fun pushLiveWaveformFrame(
            context: Context,
            waveformSamples: FloatArray,
            energy: Float,
            bassEnergy: Float,
            hasSignal: Boolean,
            isPlaying: Boolean
        ) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, LumaWidgetProvider::class.java))
            if (ids.isEmpty()) return

            var expandedBmp: android.graphics.Bitmap? = null
            var mediumBmp: android.graphics.Bitmap? = null

            for (appWidgetId in ids) {
                val bucket = resolveBucketForWidget(manager, appWidgetId)
                if (bucket == WidgetSizeBucket.COMPACT) continue

                val bmp = if (bucket == WidgetSizeBucket.EXPANDED) {
                    expandedBmp ?: WidgetArtworkRenderer.renderLiveWaveformRing(
                        sizePx = 148,
                        waveformSamples = waveformSamples,
                        energy = energy,
                        bassEnergy = bassEnergy,
                        hasSignal = hasSignal,
                        isPlaying = isPlaying
                    ).also { expandedBmp = it }
                } else {
                    mediumBmp ?: WidgetArtworkRenderer.renderLiveWaveformRing(
                        sizePx = 96,
                        waveformSamples = waveformSamples,
                        energy = energy,
                        bassEnergy = bassEnergy,
                        hasSignal = hasSignal,
                        isPlaying = isPlaying
                    ).also { mediumBmp = it }
                } ?: continue

                val partial = RemoteViews(appContext.packageName, layoutForBucket(bucket))
                partial.setImageViewBitmap(R.id.widget_waveform_ring, bmp)
                if (bucket == WidgetSizeBucket.EXPANDED) {
                    partial.setTextViewText(
                        R.id.widget_status_label,
                        when {
                            !isPlaying -> "EN PAUSA"
                            hasSignal -> "EN VIVO"
                            else -> "SONANDO"
                        }
                    )
                }
                runCatching {
                    manager.partiallyUpdateAppWidget(appWidgetId, partial)
                }
            }
        }

        private fun renderAndPushAsync(
            context: Context,
            widgetIds: IntArray,
            snapshot: WidgetSnapshot,
            token: Long
        ) {
            val manager = AppWidgetManager.getInstance(context)
            val renderedByBucket = HashMap<WidgetSizeBucket, WidgetArtworkBundle>(3)

            for (appWidgetId in widgetIds) {
                if (latestUpdateToken.get() != token) return
                val bucket = resolveBucketForWidget(manager, appWidgetId)
                val artwork = renderedByBucket.getOrPut(bucket) {
                    WidgetArtworkRenderer.loadOrRender(
                        context = context,
                        artUriString = snapshot.artworkUriString,
                        mediaUriString = snapshot.mediaUriString,
                        bucket = bucket
                    )
                }
                if (latestUpdateToken.get() != token) return
                val views = buildRemoteViews(
                    context = context,
                    bucket = bucket,
                    snapshot = snapshot,
                    artwork = artwork
                )
                manager.updateAppWidget(appWidgetId, views)
            }
        }

        private fun resolveBucketForWidget(
            manager: AppWidgetManager,
            appWidgetId: Int
        ): WidgetSizeBucket {
            val options = runCatching { manager.getAppWidgetOptions(appWidgetId) }.getOrNull()
            val minW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250) ?: 250
            val minH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 64) ?: 64
            return WidgetSizeBucket.resolve(minWidthDp = minW, minHeightDp = minH)
        }

        private fun layoutForBucket(bucket: WidgetSizeBucket): Int = when (bucket) {
            WidgetSizeBucket.COMPACT -> R.layout.widget_luma_player
            WidgetSizeBucket.MEDIUM -> R.layout.widget_aureo_medium
            WidgetSizeBucket.EXPANDED -> R.layout.widget_aureo_expanded
        }

        private fun buildRemoteViews(
            context: Context,
            bucket: WidgetSizeBucket,
            snapshot: WidgetSnapshot,
            artwork: WidgetArtworkBundle?
        ): RemoteViews {
            val views = RemoteViews(context.packageName, layoutForBucket(bucket))
            views.setTextViewText(R.id.widget_title, snapshot.title)
            views.setTextViewText(R.id.widget_subtitle, snapshot.subtitle)
            views.setImageViewResource(
                R.id.widget_play_pause,
                if (snapshot.isPlaying) R.drawable.ic_pause_widget else R.drawable.ic_play_widget
            )

            val coverBmp = artwork?.coverBitmap?.takeUnless { it.isRecycled }
            val bgBmp = artwork?.backdropBitmap?.takeUnless { it.isRecycled }

            if (coverBmp != null) {
                views.setImageViewBitmap(R.id.widget_artwork, coverBmp)
            } else {
                views.setImageViewResource(R.id.widget_artwork, R.drawable.widget_artwork_placeholder)
            }

            if (bgBmp != null) {
                views.setImageViewBitmap(R.id.widget_bg_art, bgBmp)
                views.setViewVisibility(R.id.widget_bg_art, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_bg_art, View.GONE)
            }

            if (bucket == WidgetSizeBucket.EXPANDED || bucket == WidgetSizeBucket.MEDIUM) {
                val ringSize = if (bucket == WidgetSizeBucket.EXPANDED) 180 else 108
                val ringBmp = WidgetArtworkRenderer.renderCircularWaveformRing(
                    sizePx = ringSize,
                    trackSeed = snapshot.title,
                    isPlaying = snapshot.isPlaying
                )
                if (ringBmp != null) {
                    views.setImageViewBitmap(R.id.widget_waveform_ring, ringBmp)
                }
            }
            if (bucket == WidgetSizeBucket.EXPANDED) {
                views.setTextViewText(
                    R.id.widget_status_label,
                    if (snapshot.isPlaying) "SONANDO" else "EN PAUSA"
                )
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                10,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)
            views.setOnClickPendingIntent(R.id.widget_play_pause, broadcastPending(context, ACTION_PLAY_PAUSE, 11))
            views.setOnClickPendingIntent(R.id.widget_next, broadcastPending(context, ACTION_NEXT, 12))
            views.setOnClickPendingIntent(R.id.widget_prev, broadcastPending(context, ACTION_PREV, 13))
            return views
        }

        private fun broadcastPending(context: Context, action: String, reqCode: Int): PendingIntent {
            val intent = Intent(context, LumaWidgetProvider::class.java).apply {
                this.action = action
            }
            return PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun currentSnapshot(context: Context): WidgetSnapshot {
            val player = LumaMediaService.activePlayer
            val activeItem = player?.currentMediaItem
            val meta = activeItem?.mediaMetadata
            if (activeItem != null && meta != null) {
                val snap = WidgetSnapshot(
                    title = meta.title?.toString()?.takeIf { it.isNotBlank() }
                        ?: context.getString(R.string.no_track_playing),
                    subtitle = meta.artist?.toString()?.takeIf { it.isNotBlank() }
                        ?: context.getString(R.string.tap_to_open),
                    isPlaying = player.isPlaying,
                    artworkUriString = meta.artworkUri?.toString(),
                    mediaUriString = activeItem.localConfiguration?.uri?.toString()
                )
                persistSnapshotIfRealTrack(context, snap)
                return snap
            }
            // Fallback to persisted snapshot so closing/reopening the app keeps metadata + artwork intact
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedTitle = prefs.getString(KEY_TITLE, null)
            val savedSubtitle = prefs.getString(KEY_SUBTITLE, null)
            return WidgetSnapshot(
                title = savedTitle?.takeIf { it.isNotBlank() } ?: context.getString(R.string.no_track_playing),
                subtitle = savedSubtitle?.takeIf { it.isNotBlank() } ?: context.getString(R.string.tap_to_open),
                isPlaying = false,
                artworkUriString = prefs.getString(KEY_ART_URI, null)?.takeIf { it.isNotBlank() },
                mediaUriString = prefs.getString(KEY_MEDIA_URI, null)?.takeIf { it.isNotBlank() }
            )
        }

        private fun persistSnapshotIfRealTrack(context: Context, snapshot: WidgetSnapshot) {
            val noTrack = context.getString(R.string.no_track_playing)
            if (snapshot.title.isBlank() || snapshot.title == noTrack) return
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TITLE, snapshot.title)
                .putString(KEY_SUBTITLE, snapshot.subtitle)
                .putString(KEY_ART_URI, snapshot.artworkUriString)
                .putString(KEY_MEDIA_URI, snapshot.mediaUriString)
                .apply()
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val appContext = context.applicationContext
        val snapshot = currentSnapshot(appContext)
        val token = latestUpdateToken.incrementAndGet()
        val pendingResult = goAsync()
        renderExecutor.execute {
            try {
                renderAndPushAsync(appContext, appWidgetIds, snapshot, token)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val appContext = context.applicationContext
        val snapshot = currentSnapshot(appContext)
        val token = latestUpdateToken.incrementAndGet()
        val pendingResult = goAsync()
        renderExecutor.execute {
            try {
                renderAndPushAsync(appContext, intArrayOf(appWidgetId), snapshot, token)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val serviceAction = when (intent.action) {
            ACTION_PLAY_PAUSE -> LumaMediaService.ACTION_PLAY_PAUSE
            ACTION_NEXT -> LumaMediaService.ACTION_NEXT
            ACTION_PREV -> LumaMediaService.ACTION_PREV
            else -> null
        } ?: return

        val serviceIntent = Intent(context, LumaMediaService::class.java).apply {
            action = serviceAction
        }
        runCatching {
            ContextCompat.startForegroundService(context, serviceIntent)
        }
    }
}
