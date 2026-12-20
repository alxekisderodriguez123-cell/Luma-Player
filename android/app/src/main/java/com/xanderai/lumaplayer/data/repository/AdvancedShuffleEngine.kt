package com.xanderai.lumaplayer.data.repository

import com.xanderai.lumaplayer.data.model.AudioBlacklistEntry
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.BlacklistTargetType
import com.xanderai.lumaplayer.data.model.ShuffleConfig
import com.xanderai.lumaplayer.data.model.TrackPlayStats
import kotlin.random.Random

/**
 * Balanced, configurable shuffle engine supporting:
 * - Blacklist exclusion (tracks & artists) without touching files.
 * - Avoidance of recently played tracks.
 * - Consecutive same-artist reduction.
 * - Session-level repeat avoidance.
 * - Optional weighting toward least-played tracks.
 * - Album-level shuffle preserving original track order inside each album.
 */
object AdvancedShuffleEngine {

    fun filterBlacklisted(
        tracks: List<AudioTrack>,
        blacklist: List<AudioBlacklistEntry>
    ): List<AudioTrack> {
        if (blacklist.isEmpty()) return tracks
        val blockedTrackIds = blacklist
            .filter { it.targetType == BlacklistTargetType.TRACK }
            .mapNotNull { it.trackId }
            .toHashSet()
        val blockedArtists = blacklist
            .filter { it.targetType == BlacklistTargetType.ARTIST }
            .mapNotNull { it.artistName?.trim()?.lowercase() }
            .filter { it.isNotEmpty() }
            .toHashSet()
        return tracks.filter { track ->
            track.id !in blockedTrackIds && track.artist.trim().lowercase() !in blockedArtists
        }
    }

    fun buildSmartShuffledList(
        sourceTracks: List<AudioTrack>,
        config: ShuffleConfig,
        statsByTrackId: Map<Long, TrackPlayStats>,
        recentPlayedIds: List<Long>,
        sessionPlayedIds: Set<Long>,
        blacklist: List<AudioBlacklistEntry>,
        random: Random = Random.Default
    ): List<AudioTrack> {
        if (sourceTracks.isEmpty()) return emptyList()
        val eligible = filterBlacklisted(sourceTracks, blacklist)
            .ifEmpty { return emptyList() }
        if (eligible.size == 1) return eligible

        val recentWindowSize = (eligible.size / 3).coerceIn(3, 18)
        val recentSet = if (config.avoidRecent) {
            recentPlayedIds.take(recentWindowSize).toHashSet()
        } else emptySet()

        val unseenPool = if (config.noRepeatSession) {
            eligible.filter { it.id !in sessionPlayedIds }.ifEmpty { eligible }
        } else eligible

        val maxPlayCount = statsByTrackId.values.maxOfOrNull { it.playCount } ?: 0
        val remaining = unseenPool.toMutableList()
        val result = ArrayList<AudioTrack>(eligible.size)
        var lastArtist = ""
        var prevArtist = ""

        while (remaining.isNotEmpty()) {
            val weights = DoubleArray(remaining.size) { idx ->
                val t = remaining[idx]
                var w = 1.0
                if (config.avoidRecent && t.id in recentSet) {
                    w *= 0.14
                }
                if (config.reduceSameArtist && lastArtist.isNotEmpty()) {
                    val a = t.artist.trim().lowercase()
                    if (a == lastArtist) {
                        w *= 0.08
                    } else if (a == prevArtist) {
                        w *= 0.42
                    }
                }
                if (config.prioritizeLeastPlayed && maxPlayCount > 0) {
                    val plays = statsByTrackId[t.id]?.playCount ?: 0
                    val ratio = 1.0 - (plays.toDouble() / (maxPlayCount + 1).toDouble())
                    w *= (0.45 + ratio * 1.45)
                }
                // Add slight organic jitter so results never feel deterministic
                w * (0.75 + random.nextDouble() * 0.5)
            }
            val pickIdx = weightedPickIndex(weights, random)
            val chosen = remaining.removeAt(pickIdx)
            result.add(chosen)
            prevArtist = lastArtist
            lastArtist = chosen.artist.trim().lowercase()
        }

        // If session filter left out already-played tracks and caller requested a full queue, append them shuffled at the tail
        if (config.noRepeatSession && unseenPool.size < eligible.size) {
            val unseenIds = unseenPool.map { it.id }.toHashSet()
            val remainder = eligible.filter { it.id !in unseenIds }.shuffled(random)
            result.addAll(remainder)
        }

        return result
    }

    /**
     * Picks random albums (avoiding repeating albums until all are exhausted)
     * and keeps each album's tracks in original trackNumber / title order.
     */
    fun buildAlbumShuffledQueue(
        sourceTracks: List<AudioTrack>,
        blacklist: List<AudioBlacklistEntry>,
        playedAlbumKeys: Set<String> = emptySet(),
        random: Random = Random.Default
    ): Pair<List<AudioTrack>, List<String>> {
        val eligible = filterBlacklisted(sourceTracks, blacklist)
            .ifEmpty { return emptyList<AudioTrack>() to emptyList() }

        val albumGroups = eligible.groupBy { "${it.albumId}_${it.album.trim().lowercase()}" }
        val allKeys = albumGroups.keys.toList()
        val unplayedKeys = allKeys.filter { it !in playedAlbumKeys }.shuffled(random)
        val alreadyPlayedKeys = allKeys.filter { it in playedAlbumKeys }.shuffled(random)
        val orderedKeys = if (unplayedKeys.isNotEmpty()) unplayedKeys + alreadyPlayedKeys else allKeys.shuffled(random)

        val queue = ArrayList<AudioTrack>(eligible.size)
        orderedKeys.forEach { key ->
            val tracks = albumGroups[key].orEmpty()
                .sortedWith(
                    compareBy<AudioTrack>(
                        { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE },
                        { it.title.lowercase() }
                    )
                )
            queue.addAll(tracks)
        }
        return queue to orderedKeys
    }

    private fun weightedPickIndex(weights: DoubleArray, random: Random): Int {
        var total = 0.0
        for (w in weights) total += w.coerceAtLeast(0.0001)
        var r = random.nextDouble() * total
        for (i in weights.indices) {
            r -= weights[i].coerceAtLeast(0.0001)
            if (r <= 0.0) return i
        }
        return weights.lastIndex
    }
}
