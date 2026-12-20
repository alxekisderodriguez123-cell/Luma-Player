package com.xanderai.lumaplayer.data.repository

import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.ListeningStatsSummary
import com.xanderai.lumaplayer.data.model.MediaKind
import com.xanderai.lumaplayer.data.model.PlayEventRecord
import com.xanderai.lumaplayer.data.model.RankedAlbumStat
import com.xanderai.lumaplayer.data.model.RankedArtistStat
import com.xanderai.lumaplayer.data.model.RankedTrackStat
import com.xanderai.lumaplayer.data.model.StatsPeriod
import com.xanderai.lumaplayer.data.model.TrackPlayStats

object ListeningStatsEngine {

    const val SOURCE_LOCAL = "LOCAL"
    const val SOURCE_ONLINE = "ONLINE"

    fun computeTrackStatsMap(events: List<PlayEventRecord>): Map<Long, TrackPlayStats> {
        if (events.isEmpty()) return emptyMap()
        val counts = HashMap<Long, Int>()
        val durations = HashMap<Long, Long>()
        val lastPlayed = HashMap<Long, Long>()
        events.forEach { ev ->
            if (ev.source == SOURCE_LOCAL && ev.kind == MediaKind.AUDIO.name) {
                counts[ev.mediaId] = (counts[ev.mediaId] ?: 0) + 1
                durations[ev.mediaId] = (durations[ev.mediaId] ?: 0L) + ev.listenedMs.coerceAtLeast(0L)
                val prev = lastPlayed[ev.mediaId] ?: 0L
                if (ev.playedAt > prev) lastPlayed[ev.mediaId] = ev.playedAt
            }
        }
        return counts.keys.associateWith { trackId ->
            TrackPlayStats(
                trackId = trackId,
                playCount = counts[trackId] ?: 0,
                totalListenMs = durations[trackId] ?: 0L,
                lastPlayedAt = lastPlayed[trackId] ?: 0L
            )
        }
    }

    fun buildSummary(
        period: StatsPeriod,
        allTracks: List<AudioTrack>,
        allEvents: List<PlayEventRecord>,
        nowMs: Long = System.currentTimeMillis()
    ): ListeningStatsSummary {
        val minTs = period.windowMs?.let { nowMs - it } ?: Long.MIN_VALUE
        val scoped = allEvents.filter { it.playedAt >= minTs }

        val localEvents = scoped.filter { it.source == SOURCE_LOCAL && it.kind == MediaKind.AUDIO.name }
        val onlineEvents = scoped.filter { it.source == SOURCE_ONLINE }

        val trackMap = allTracks.associateBy { it.id }

        val localCounts = HashMap<Long, Int>()
        val localListen = HashMap<Long, Long>()
        val localLastPlayed = HashMap<Long, Long>()

        val artistCounts = HashMap<String, Int>()
        val artistListen = HashMap<String, Long>()
        val albumCounts = HashMap<Pair<String, String>, Int>()
        val albumListen = HashMap<Pair<String, String>, Long>()

        var totalLocalListenMs = 0L
        localEvents.forEach { ev ->
            val listen = ev.listenedMs.coerceAtLeast(0L)
            totalLocalListenMs += listen
            localCounts[ev.mediaId] = (localCounts[ev.mediaId] ?: 0) + 1
            localListen[ev.mediaId] = (localListen[ev.mediaId] ?: 0L) + listen
            val prev = localLastPlayed[ev.mediaId] ?: 0L
            if (ev.playedAt > prev) localLastPlayed[ev.mediaId] = ev.playedAt

            val track = trackMap[ev.mediaId]
            val artist = track?.artist?.takeIf { it.isNotBlank() }
                ?: ev.artistSnapshot.ifBlank { "Artista desconocido" }
            val album = track?.album?.takeIf { it.isNotBlank() }
                ?: ev.albumSnapshot.ifBlank { "Álbum desconocido" }

            artistCounts[artist] = (artistCounts[artist] ?: 0) + 1
            artistListen[artist] = (artistListen[artist] ?: 0L) + listen

            val albKey = album to artist
            albumCounts[albKey] = (albumCounts[albKey] ?: 0) + 1
            albumListen[albKey] = (albumListen[albKey] ?: 0L) + listen
        }

        val rankedPlayedTracks = localCounts.entries
            .mapNotNull { (trackId, count) ->
                val track = trackMap[trackId] ?: return@mapNotNull null
                RankedTrackStat(
                    track = track,
                    playCount = count,
                    totalListenMs = localListen[trackId] ?: 0L,
                    lastPlayedAt = localLastPlayed[trackId] ?: 0L
                )
            }
            .sortedWith(compareByDescending<RankedTrackStat> { it.playCount }.thenByDescending { it.totalListenMs })

        val mostRepeated = rankedPlayedTracks
            .filter { it.playCount >= 2 }
            .take(15)

        val leastPlayed = allTracks
            .map { track ->
                RankedTrackStat(
                    track = track,
                    playCount = localCounts[track.id] ?: 0,
                    totalListenMs = localListen[track.id] ?: 0L,
                    lastPlayedAt = localLastPlayed[track.id] ?: 0L
                )
            }
            .sortedWith(compareBy<RankedTrackStat> { it.playCount }.thenBy { it.lastPlayedAt }.thenBy { it.track.title.lowercase() })
            .take(20)

        val totalArtistPlays = localEvents.size.coerceAtLeast(1)
        val topArtists = artistCounts.entries
            .map { (artist, count) ->
                RankedArtistStat(
                    artist = artist,
                    playCount = count,
                    totalListenMs = artistListen[artist] ?: 0L,
                    shareFraction = count.toFloat() / totalArtistPlays.toFloat()
                )
            }
            .sortedWith(compareByDescending<RankedArtistStat> { it.playCount }.thenByDescending { it.totalListenMs })
            .take(15)

        val topAlbums = albumCounts.entries
            .map { (key, count) ->
                RankedAlbumStat(
                    album = key.first,
                    artist = key.second,
                    playCount = count,
                    totalListenMs = albumListen[key] ?: 0L
                )
            }
            .sortedWith(compareByDescending<RankedAlbumStat> { it.playCount }.thenByDescending { it.totalListenMs })
            .take(15)

        val totalOnlineListenMs = onlineEvents.sumOf { it.listenedMs.coerceAtLeast(0L) }

        return ListeningStatsSummary(
            period = period,
            totalLocalPlays = localEvents.size,
            totalLocalListenMs = totalLocalListenMs,
            totalOnlinePlays = onlineEvents.size,
            totalOnlineListenMs = totalOnlineListenMs,
            topTracks = rankedPlayedTracks.take(20),
            mostRepeatedTracks = mostRepeated,
            leastPlayedTracks = leastPlayed,
            topArtists = topArtists,
            topAlbums = topAlbums,
            recentLocalHistory = localEvents.take(40),
            recentOnlineHistory = onlineEvents.take(25)
        )
    }
}
