package com.xanderai.lumaplayer.data.repository

import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.DuplicateGroup

data class VerifiedDuplicatePlan(
    val tracksToDelete: List<AudioTrack>,
    val tracksToKeep: List<AudioTrack>,
    val blockedGroupSignatures: Set<String>,
    val mismatchedIds: Set<Long>
) {
    val canExecute: Boolean
        get() = tracksToDelete.isNotEmpty() && blockedGroupSignatures.isEmpty() && mismatchedIds.isEmpty()
}

/**
 * Single source of truth protecting duplicate track removal at both the UI layer
 * and the execution layer before invoking MediaStore deletion.
 *
 * Guarantees:
 * - Never allows deleting all copies of any duplicate group.
 * - Verifies every requested track still matches the current live library record
 *   (ID, content URI, file path, and byte size).
 * - Exposes explicit lists of tracks to keep vs. delete for user confirmation.
 */
object DuplicateDeletionGuard {

    fun matchesLiveRecord(candidate: AudioTrack, live: AudioTrack): Boolean {
        if (candidate.id != live.id) return false
        if (candidate.contentUri != live.contentUri) return false
        if (candidate.filePath.isNotBlank() && live.filePath.isNotBlank() && candidate.filePath != live.filePath) {
            return false
        }
        if (candidate.sizeBytes > 0L && live.sizeBytes > 0L && candidate.sizeBytes != live.sizeBytes) {
            return false
        }
        return true
    }

    fun buildSafePlan(
        groups: List<DuplicateGroup>,
        requestedTracks: List<AudioTrack>,
        liveLibrary: List<AudioTrack>
    ): VerifiedDuplicatePlan {
        if (requestedTracks.isEmpty()) {
            return VerifiedDuplicatePlan(
                tracksToDelete = emptyList(),
                tracksToKeep = emptyList(),
                blockedGroupSignatures = emptySet(),
                mismatchedIds = emptySet()
            )
        }

        val liveById = liveLibrary.associateBy { it.id }
        val requestedById = requestedTracks.associateBy { it.id }
        val mismatchedIds = LinkedHashSet<Long>()
        val validatedDeleteIds = LinkedHashSet<Long>()

        requestedById.forEach { (id, candidate) ->
            val live = liveById[id]
            if (live == null || !matchesLiveRecord(candidate, live)) {
                mismatchedIds.add(id)
            } else {
                validatedDeleteIds.add(id)
            }
        }

        val blockedSignatures = LinkedHashSet<String>()
        val deleteResult = LinkedHashMap<Long, AudioTrack>()
        val keepResult = LinkedHashMap<Long, AudioTrack>()

        groups.forEach { group ->
            val liveGroupTracks = group.tracks.mapNotNull { t ->
                val live = liveById[t.id]
                if (live != null && matchesLiveRecord(t, live)) live else null
            }.distinctBy { it.id }

            if (liveGroupTracks.size < 2) {
                // Group no longer has multiple valid live copies; never delete blindly here
                if (liveGroupTracks.any { it.id in validatedDeleteIds }) {
                    blockedSignatures.add(group.signature)
                }
                return@forEach
            }

            val selectedInGroup = liveGroupTracks.filter { it.id in validatedDeleteIds }
            if (selectedInGroup.isEmpty()) return@forEach

            val keptInGroup = liveGroupTracks.filter { it.id !in validatedDeleteIds }
            if (keptInGroup.isEmpty()) {
                // Hard safety invariant: block wiping every copy in a group
                blockedSignatures.add(group.signature)
            } else {
                selectedInGroup.forEach { deleteResult[it.id] = it }
                keptInGroup.forEach { keepResult[it.id] = it }
            }
        }

        // Reject any requested track that wasn't part of a valid safe duplicate group
        val safeIds = deleteResult.keys
        validatedDeleteIds.forEach { id ->
            if (id !in safeIds && blockedSignatures.isEmpty()) {
                mismatchedIds.add(id)
            }
        }

        return VerifiedDuplicatePlan(
            tracksToDelete = deleteResult.values.toList(),
            tracksToKeep = keepResult.values.toList(),
            blockedGroupSignatures = blockedSignatures,
            mismatchedIds = mismatchedIds
        )
    }
}
