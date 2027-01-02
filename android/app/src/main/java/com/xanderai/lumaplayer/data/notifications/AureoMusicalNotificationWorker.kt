package com.xanderai.lumaplayer.data.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.xanderai.lumaplayer.LumaApplication
import com.xanderai.lumaplayer.data.model.MediaKind
import com.xanderai.lumaplayer.data.model.StatsPeriod
import com.xanderai.lumaplayer.data.repository.ListeningStatsEngine
import com.xanderai.lumaplayer.data.repository.MediaLibraryNotifier
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

/**
 * Periodic offline WorkManager task delivering:
 * 1) Calm, deduplicated musical prompts when enabled.
 * 2) Weekly listening recap computed strictly from real Room play events.
 */
class AureoMusicalNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        private const val WORK_NAME = "aureo_musical_notifications_periodic"
        private const val WEEK_MS = 7L * 24L * 60L * 60L * 1000L

        fun syncSchedule(
            context: Context,
            notificationsEnabled: Boolean,
            promptsEnabled: Boolean,
            weeklyRecapEnabled: Boolean
        ) {
            val wm = WorkManager.getInstance(context.applicationContext)
            if (!notificationsEnabled || (!promptsEnabled && !weeklyRecapEnabled)) {
                wm.cancelUniqueWork(WORK_NAME)
                return
            }
            val request = PeriodicWorkRequestBuilder<AureoMusicalNotificationWorker>(
                repeatInterval = 12L,
                repeatIntervalTimeUnit = TimeUnit.HOURS
            )
                .setInitialDelay(6L, TimeUnit.HOURS)
                .build()
            wm.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }

    override suspend fun doWork(): Result {
        val app = applicationContext as? LumaApplication ?: return Result.success()
        val settings = runCatching { app.preferences.settingsFlow.first() }.getOrNull()
            ?: return Result.success()
        if (!settings.notificationsEnabled) return Result.success()

        val notifier = MediaLibraryNotifier(applicationContext)
        val nowMs = System.currentTimeMillis()
        val allTracks = app.repository.audioTracks.value.ifEmpty {
            runCatching { app.scanner.scanAudioTracks() }.getOrDefault(emptyList())
        }
        val allEvents = runCatching { app.repository.playEventsFlow.first() }.getOrDefault(emptyList())

        if (settings.weeklyRecapEnabled && allEvents.isNotEmpty()) {
            val weeklySummary = ListeningStatsEngine.buildSummary(
                period = StatsPeriod.WEEK,
                allTracks = allTracks,
                allEvents = allEvents,
                nowMs = nowMs
            )
            val prevWeekListenMs = allEvents
                .filter {
                    it.source == ListeningStatsEngine.SOURCE_LOCAL &&
                        it.kind == MediaKind.AUDIO.name &&
                        it.playedAt in (nowMs - 2L * WEEK_MS) until (nowMs - WEEK_MS)
                }
                .sumOf { it.listenedMs.coerceAtLeast(0L) }

            notifier.postWeeklyRecapIfDue(
                weeklySummary = weeklySummary,
                previousWeekListenMs = prevWeekListenMs,
                nowMs = nowMs
            )
        }

        if (settings.musicalPromptsEnabled && allTracks.isNotEmpty()) {
            val latestTrack = allEvents
                .firstOrNull { it.source == ListeningStatsEngine.SOURCE_LOCAL && it.kind == MediaKind.AUDIO.name }
                ?.let { ev -> allTracks.find { it.id == ev.mediaId } }
                ?: allTracks.firstOrNull()

            notifier.postMusicalPromptIfDue(
                recentTrack = latestTrack,
                totalTracks = allTracks.size,
                nowMs = nowMs
            )
        }

        return Result.success()
    }
}
