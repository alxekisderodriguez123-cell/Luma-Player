package com.xanderai.lumaplayer.studio.model

import android.net.Uri
import kotlin.math.max
import kotlin.math.min

enum class StudioFilterPreset(val label: String, val shaderMode: Int) {
    NONE("Original", 0),
    BW("Blanco y Negro", 1),
    SEPIA("Sepia", 2),
    VINTAGE("Vintage", 3),
    COOL_CINEMA("Cine Frío", 4),
    GLITCH_RGB("Glitch RGB", 5),
    SOFT_BLUR("Desenfoque", 6)
}

data class StudioVisualAdjustments(
    val brightness: Float = 0f,     // -0.45f .. +0.45f
    val contrast: Float = 1f,       //  0.55f ..  1.75f
    val saturation: Float = 1f,     //  0.00f ..  2.00f
    val temperature: Float = 0f,    // -1.00f .. +1.00f
    val filter: StudioFilterPreset = StudioFilterPreset.NONE
) {
    fun isDefault(): Boolean {
        return brightness == 0f &&
            contrast == 1f &&
            saturation == 1f &&
            temperature == 0f &&
            filter == StudioFilterPreset.NONE
    }

    companion object {
        val DEFAULT = StudioVisualAdjustments()
    }
}

data class StudioClip(
    val id: String,
    val sourceUri: String,
    val sourceMediaId: Long? = null,
    val title: String,
    val sourceDurationMs: Long,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = sourceDurationMs,
    val speed: Float = 1f,
    val originalVolume: Float = 1f,
    val originalMuted: Boolean = false,
    val width: Int = 1280,
    val height: Int = 720,
    val rotationDeg: Int = 0
) {
    val safeSpeed: Float
        get() = speed.coerceIn(0.25f, 4.0f)

    val safeTrimStartMs: Long
        get() = trimStartMs.coerceIn(0L, max(0L, sourceDurationMs - 250L))

    val safeTrimEndMs: Long
        get() = trimEndMs.coerceIn(min(sourceDurationMs, safeTrimStartMs + 250L), max(250L, sourceDurationMs))

    val trimmedSourceDurationMs: Long
        get() = (safeTrimEndMs - safeTrimStartMs).coerceAtLeast(250L)

    val effectiveDurationMs: Long
        get() = (trimmedSourceDurationMs / safeSpeed).toLong().coerceAtLeast(250L)

    val displayWidth: Int
        get() = if (rotationDeg % 180 != 0) height.coerceAtLeast(1) else width.coerceAtLeast(1)

    val displayHeight: Int
        get() = if (rotationDeg % 180 != 0) width.coerceAtLeast(1) else height.coerceAtLeast(1)
}

data class StudioAudioTrackItem(
    val id: String,
    val sourceUri: String,
    val sourceTrackId: Long? = null,
    val title: String,
    val artist: String = "",
    val sourceDurationMs: Long,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = sourceDurationMs,
    val timelineOffsetMs: Long = 0L,
    val volume: Float = 0.8f,
    val muted: Boolean = false
) {
    val safeTrimStartMs: Long
        get() = trimStartMs.coerceIn(0L, max(0L, sourceDurationMs - 500L))

    val safeTrimEndMs: Long
        get() = trimEndMs.coerceIn(min(sourceDurationMs, safeTrimStartMs + 500L), max(500L, sourceDurationMs))

    val effectiveDurationMs: Long
        get() = (safeTrimEndMs - safeTrimStartMs).coerceAtLeast(500L)
}

enum class StudioExportResolution(
    val label: String,
    val longSide: Int,
    val shortSide: Int,
    val baseBitrateBps: Int
) {
    HD_480P("480p", 854, 480, 2_200_000),
    HD_720P("720p", 1280, 720, 4_800_000),
    FHD_1080P("1080p", 1920, 1080, 8_500_000)
}

enum class StudioExportFps(val fps: Int, val label: String) {
    FPS_24(24, "24 fps"),
    FPS_30(30, "30 fps"),
    FPS_60(60, "60 fps")
}

enum class StudioExportQuality(val label: String, val bitrateScale: Float) {
    COMPACT("Ligera", 0.68f),
    MOBILE_BALANCED("Estándar", 1.0f),
    HIGH("Alta", 1.45f)
}

data class StudioExportConfig(
    val resolution: StudioExportResolution = StudioExportResolution.HD_720P,
    val fps: StudioExportFps = StudioExportFps.FPS_30,
    val quality: StudioExportQuality = StudioExportQuality.MOBILE_BALANCED,
    val matchSourceOrientation: Boolean = true
) {
    fun resolveOutputDimensions(primaryClip: StudioClip?): Pair<Int, Int> {
        val isPortrait = if (matchSourceOrientation && primaryClip != null) {
            primaryClip.displayHeight > primaryClip.displayWidth
        } else {
            false
        }
        val rawW = if (isPortrait) resolution.shortSide else resolution.longSide
        val rawH = if (isPortrait) resolution.longSide else resolution.shortSide
        // Ensure dimensions are multiples of 16 for broad hardware H.264 encoder compatibility
        val alignedW = ((rawW + 8) / 16) * 16
        val alignedH = ((rawH + 8) / 16) * 16
        return alignedW.coerceAtLeast(320) to alignedH.coerceAtLeast(320)
    }

    fun resolveVideoBitrateBps(): Int {
        val fpsScale = when (fps) {
            StudioExportFps.FPS_24 -> 0.88f
            StudioExportFps.FPS_30 -> 1.0f
            StudioExportFps.FPS_60 -> 1.38f
        }
        return (resolution.baseBitrateBps * quality.bitrateScale * fpsScale)
            .toInt()
            .coerceIn(1_200_000, 16_000_000)
    }
}

data class StudioProject(
    val id: String,
    val name: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val clips: List<StudioClip> = emptyList(),
    val audioTrack: StudioAudioTrackItem? = null,
    val adjustments: StudioVisualAdjustments = StudioVisualAdjustments.DEFAULT,
    val exportConfig: StudioExportConfig = StudioExportConfig()
) {
    val totalDurationMs: Long
        get() = clips.sumOf { it.effectiveDurationMs }
}

sealed interface StudioExportState {
    data object Idle : StudioExportState
    data class Exporting(
        val progress: Float,
        val stageLabel: String,
        val clipIndex: Int,
        val totalClips: Int,
        val outputName: String
    ) : StudioExportState

    data class Completed(
        val outputUri: Uri,
        val displayName: String,
        val fileSizeBytes: Long
    ) : StudioExportState

    data object Cancelled : StudioExportState
    data class Error(val message: String) : StudioExportState
}

data class StudioMissingSources(
    val missingClipIds: Set<String> = emptySet(),
    val missingAudio: Boolean = false
) {
    val hasMissing: Boolean
        get() = missingClipIds.isNotEmpty() || missingAudio
}

data class StudioClipPlacement(
    val clipIndex: Int,
    val clip: StudioClip,
    val timelineStartMs: Long,
    val timelineEndMs: Long
)

data class StudioTimelineLocation(
    val clipIndex: Int,
    val clip: StudioClip,
    val sourcePositionMs: Long,
    val clipTimelineStartMs: Long,
    val clipTimelineEndMs: Long
)

object StudioTimelineMath {
    val SPEED_OPTIONS: List<Float> = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    fun placements(clips: List<StudioClip>): List<StudioClipPlacement> {
        var cursor = 0L
        return clips.mapIndexed { index, clip ->
            val end = cursor + clip.effectiveDurationMs
            val item = StudioClipPlacement(
                clipIndex = index,
                clip = clip,
                timelineStartMs = cursor,
                timelineEndMs = end
            )
            cursor = end
            item
        }
    }

    fun totalDurationMs(clips: List<StudioClip>): Long {
        return clips.sumOf { it.effectiveDurationMs }
    }

    fun locateAt(clips: List<StudioClip>, timelinePosMs: Long): StudioTimelineLocation? {
        if (clips.isEmpty()) return null
        val total = totalDurationMs(clips)
        val clamped = timelinePosMs.coerceIn(0L, total)
        var cursor = 0L
        clips.forEachIndexed { index, clip ->
            val dur = clip.effectiveDurationMs
            val end = cursor + dur
            if (clamped <= end || index == clips.lastIndex) {
                val offsetInClip = (clamped - cursor).coerceIn(0L, dur)
                val sourcePos = (clip.safeTrimStartMs + (offsetInClip * clip.safeSpeed).toLong())
                    .coerceIn(clip.safeTrimStartMs, clip.safeTrimEndMs)
                return StudioTimelineLocation(
                    clipIndex = index,
                    clip = clip,
                    sourcePositionMs = sourcePos,
                    clipTimelineStartMs = cursor,
                    clipTimelineEndMs = end
                )
            }
            cursor = end
        }
        return null
    }

    /**
     * Splits the clip covering [timelinePosMs] at the playhead if both halves remain >= 300ms.
     * Returns null if playhead is too close to an edge or no clip covers it.
     */
    fun splitAtPlayhead(
        clips: List<StudioClip>,
        timelinePosMs: Long,
        newIdProvider: () -> String
    ): Pair<List<StudioClip>, String>? {
        val loc = locateAt(clips, timelinePosMs) ?: return null
        val clip = loc.clip
        val minPartEffectiveMs = 300L
        val leftEffective = timelinePosMs - loc.clipTimelineStartMs
        val rightEffective = loc.clipTimelineEndMs - timelinePosMs
        if (leftEffective < minPartEffectiveMs || rightEffective < minPartEffectiveMs) {
            return null
        }
        val splitSourceMs = loc.sourcePositionMs.coerceIn(
            clip.safeTrimStartMs + 250L,
            clip.safeTrimEndMs - 250L
        )
        if (splitSourceMs - clip.safeTrimStartMs < 250L || clip.safeTrimEndMs - splitSourceMs < 250L) {
            return null
        }
        val left = clip.copy(trimEndMs = splitSourceMs)
        val rightId = newIdProvider()
        val right = clip.copy(
            id = rightId,
            trimStartMs = splitSourceMs
        )
        val updated = clips.toMutableList()
        updated[loc.clipIndex] = left
        updated.add(loc.clipIndex + 1, right)
        return updated to rightId
    }
}
