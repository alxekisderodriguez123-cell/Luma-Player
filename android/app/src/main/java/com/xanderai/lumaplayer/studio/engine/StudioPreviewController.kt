package com.xanderai.lumaplayer.studio.engine

import android.content.Context
import android.net.Uri
import android.view.Surface
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import com.xanderai.lumaplayer.studio.model.StudioAudioTrackItem
import com.xanderai.lumaplayer.studio.model.StudioClip
import com.xanderai.lumaplayer.studio.model.StudioProject
import com.xanderai.lumaplayer.studio.model.StudioTimelineMath
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class StudioPreviewUiState(
    val isPlaying: Boolean = false,
    val playheadMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val activeClipIndex: Int = 0,
    val activeClipAspectRatio: Float = 16f / 9f,
    val activeClipRotationDeg: Int = 0
)

class StudioPreviewController(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val videoPlayer: ExoPlayer = ExoPlayer.Builder(appContext).build().apply {
        playWhenReady = false
    }
    private val musicPlayer: ExoPlayer = ExoPlayer.Builder(appContext).build().apply {
        playWhenReady = false
    }

    private val _uiState = MutableStateFlow(StudioPreviewUiState())
    val uiState: StateFlow<StudioPreviewUiState> = _uiState.asStateFlow()

    private var clips: List<StudioClip> = emptyList()
    private var audioTrack: StudioAudioTrackItem? = null
    private var loadedVideoClipKey: String? = null
    private var loadedMusicKey: String? = null
    private var activeClipIdx: Int = 0
    private var outputSurface: Surface? = null
    private var tickerJob: Job? = null
    private var released = false

    init {
        videoPlayer.addListener(object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                val clip = clips.getOrNull(activeClipIdx)
                val aspect = if (videoSize.width > 0 && videoSize.height > 0) {
                    (videoSize.width.toFloat() * videoSize.pixelWidthHeightRatio) / videoSize.height.toFloat()
                } else if (clip != null) {
                    clip.displayWidth.toFloat() / clip.displayHeight.toFloat()
                } else {
                    16f / 9f
                }
                _uiState.value = _uiState.value.copy(
                    activeClipAspectRatio = aspect.coerceIn(0.25f, 4.0f)
                )
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED && _uiState.value.isPlaying) {
                    advanceToNextClipOrStop()
                }
            }
        })
    }

    fun attachVideoSurface(surface: Surface?) {
        if (released) return
        outputSurface = surface
        videoPlayer.setVideoSurface(surface)
    }

    fun syncProject(project: StudioProject) {
        if (released) return
        val prevTotal = _uiState.value.totalDurationMs
        clips = project.clips
        audioTrack = project.audioTrack
        val newTotal = StudioTimelineMath.totalDurationMs(clips)
        val clampedPlayhead = _uiState.value.playheadMs.coerceIn(0L, newTotal)

        syncMusicSource(project.audioTrack)

        if (clips.isEmpty()) {
            pause()
            videoPlayer.clearMediaItems()
            loadedVideoClipKey = null
            _uiState.value = StudioPreviewUiState(
                isPlaying = false,
                playheadMs = 0L,
                totalDurationMs = 0L
            )
            return
        }

        val loc = StudioTimelineMath.locateAt(clips, clampedPlayhead)
        if (loc != null) {
            val needReload = loadedVideoClipKey != clipMediaKey(loc.clip) || prevTotal != newTotal
            activeClipIdx = loc.clipIndex
            applyClipAudioAndSpeed(loc.clip)
            if (needReload || !videoPlayer.isPlaying && !_uiState.value.isPlaying) {
                prepareClipAtSourcePos(loc.clip, loc.sourcePositionMs, keepPlaying = _uiState.value.isPlaying)
            }
            _uiState.value = _uiState.value.copy(
                playheadMs = clampedPlayhead,
                totalDurationMs = newTotal,
                activeClipIndex = loc.clipIndex,
                activeClipAspectRatio = (loc.clip.displayWidth.toFloat() / loc.clip.displayHeight.toFloat()).coerceIn(0.25f, 4.0f),
                activeClipRotationDeg = loc.clip.rotationDeg
            )
        }
        syncMusicPlayback(clampedPlayhead, shouldPlay = _uiState.value.isPlaying)
    }

    fun seekTo(timelinePosMs: Long) {
        if (released || clips.isEmpty()) return
        val total = StudioTimelineMath.totalDurationMs(clips)
        val clamped = timelinePosMs.coerceIn(0L, total)
        val loc = StudioTimelineMath.locateAt(clips, clamped) ?: return
        val wasPlaying = _uiState.value.isPlaying

        if (activeClipIdx != loc.clipIndex || loadedVideoClipKey != clipMediaKey(loc.clip)) {
            activeClipIdx = loc.clipIndex
            prepareClipAtSourcePos(loc.clip, loc.sourcePositionMs, keepPlaying = wasPlaying)
        } else {
            applyClipAudioAndSpeed(loc.clip)
            videoPlayer.seekTo(loc.sourcePositionMs)
        }

        _uiState.value = _uiState.value.copy(
            playheadMs = clamped,
            totalDurationMs = total,
            activeClipIndex = loc.clipIndex,
            activeClipAspectRatio = (loc.clip.displayWidth.toFloat() / loc.clip.displayHeight.toFloat()).coerceIn(0.25f, 4.0f),
            activeClipRotationDeg = loc.clip.rotationDeg
        )
        syncMusicPlayback(clamped, shouldPlay = wasPlaying, forceSeek = true)
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlaying) pause() else play()
    }

    fun play() {
        if (released || clips.isEmpty()) return
        val total = StudioTimelineMath.totalDurationMs(clips)
        var startAt = _uiState.value.playheadMs
        if (startAt >= total - 80L) {
            startAt = 0L
        }
        val loc = StudioTimelineMath.locateAt(clips, startAt) ?: return
        activeClipIdx = loc.clipIndex
        prepareClipAtSourcePos(loc.clip, loc.sourcePositionMs, keepPlaying = true)
        _uiState.value = _uiState.value.copy(
            isPlaying = true,
            playheadMs = startAt,
            totalDurationMs = total,
            activeClipIndex = loc.clipIndex,
            activeClipAspectRatio = (loc.clip.displayWidth.toFloat() / loc.clip.displayHeight.toFloat()).coerceIn(0.25f, 4.0f),
            activeClipRotationDeg = loc.clip.rotationDeg
        )
        syncMusicPlayback(startAt, shouldPlay = true, forceSeek = true)
        startTicker()
    }

    fun pause() {
        if (released) return
        tickerJob?.cancel()
        tickerJob = null
        videoPlayer.playWhenReady = false
        videoPlayer.pause()
        musicPlayer.playWhenReady = false
        musicPlayer.pause()
        _uiState.value = _uiState.value.copy(isPlaying = false)
    }

    fun release() {
        if (released) return
        released = true
        tickerJob?.cancel()
        scope.cancel()
        runCatching { videoPlayer.setVideoSurface(null) }
        runCatching { videoPlayer.release() }
        runCatching { musicPlayer.release() }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            val placements = { StudioTimelineMath.placements(clips) }
            while (isActive && _uiState.value.isPlaying) {
                val list = placements()
                val currentPlacement = list.getOrNull(activeClipIdx)
                if (currentPlacement == null) {
                    pause()
                    break
                }
                val clip = currentPlacement.clip
                val rawPos = videoPlayer.currentPosition.coerceAtLeast(0L)
                if (rawPos >= clip.safeTrimEndMs - 25L && videoPlayer.playbackState != Player.STATE_BUFFERING) {
                    advanceToNextClipOrStop()
                } else {
                    val elapsedSource = (rawPos - clip.safeTrimStartMs).coerceIn(0L, clip.trimmedSourceDurationMs)
                    val clipEffective = (elapsedSource / clip.safeSpeed).toLong().coerceIn(0L, clip.effectiveDurationMs)
                    val timelinePos = (currentPlacement.timelineStartMs + clipEffective)
                        .coerceIn(0L, _uiState.value.totalDurationMs)
                    _uiState.value = _uiState.value.copy(playheadMs = timelinePos)
                    syncMusicPlayback(timelinePos, shouldPlay = true, forceSeek = false)
                }
                delay(45L)
            }
        }
    }

    private fun advanceToNextClipOrStop() {
        val nextIdx = activeClipIdx + 1
        if (nextIdx < clips.size) {
            val placements = StudioTimelineMath.placements(clips)
            val nextPlacement = placements[nextIdx]
            activeClipIdx = nextIdx
            prepareClipAtSourcePos(
                clip = nextPlacement.clip,
                sourcePosMs = nextPlacement.clip.safeTrimStartMs,
                keepPlaying = true
            )
            _uiState.value = _uiState.value.copy(
                activeClipIndex = nextIdx,
                playheadMs = nextPlacement.timelineStartMs,
                activeClipAspectRatio = (nextPlacement.clip.displayWidth.toFloat() / nextPlacement.clip.displayHeight.toFloat()).coerceIn(0.25f, 4.0f),
                activeClipRotationDeg = nextPlacement.clip.rotationDeg
            )
            syncMusicPlayback(nextPlacement.timelineStartMs, shouldPlay = true, forceSeek = false)
        } else {
            val total = StudioTimelineMath.totalDurationMs(clips)
            _uiState.value = _uiState.value.copy(playheadMs = total)
            pause()
        }
    }

    private fun prepareClipAtSourcePos(clip: StudioClip, sourcePosMs: Long, keepPlaying: Boolean) {
        val key = clipMediaKey(clip)
        if (loadedVideoClipKey != key) {
            loadedVideoClipKey = key
            val item = MediaItem.fromUri(Uri.parse(clip.sourceUri))
            videoPlayer.setMediaItem(item)
            videoPlayer.setVideoSurface(outputSurface)
            videoPlayer.prepare()
        }
        applyClipAudioAndSpeed(clip)
        videoPlayer.seekTo(sourcePosMs.coerceIn(clip.safeTrimStartMs, clip.safeTrimEndMs))
        videoPlayer.playWhenReady = keepPlaying
        if (keepPlaying) videoPlayer.play() else videoPlayer.pause()
    }

    private fun applyClipAudioAndSpeed(clip: StudioClip) {
        videoPlayer.volume = if (clip.originalMuted) 0f else clip.originalVolume.coerceIn(0f, 1f)
        videoPlayer.playbackParameters = PlaybackParameters(clip.safeSpeed)
    }

    private fun syncMusicSource(track: StudioAudioTrackItem?) {
        val key = track?.let { "${it.id}|${it.sourceUri}" }
        if (loadedMusicKey == key) {
            if (track != null) {
                musicPlayer.volume = if (track.muted) 0f else track.volume.coerceIn(0f, 1f)
            }
            return
        }
        loadedMusicKey = key
        if (track == null) {
            musicPlayer.pause()
            musicPlayer.clearMediaItems()
        } else {
            musicPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(track.sourceUri)))
            musicPlayer.prepare()
            musicPlayer.volume = if (track.muted) 0f else track.volume.coerceIn(0f, 1f)
        }
    }

    private fun syncMusicPlayback(timelinePosMs: Long, shouldPlay: Boolean, forceSeek: Boolean = false) {
        val track = audioTrack ?: return
        musicPlayer.volume = if (track.muted) 0f else track.volume.coerceIn(0f, 1f)
        if (track.muted) {
            if (musicPlayer.isPlaying) musicPlayer.pause()
            return
        }
        val windowStart = track.timelineOffsetMs.coerceAtLeast(0L)
        val windowEnd = windowStart + track.effectiveDurationMs
        if (timelinePosMs in windowStart until windowEnd) {
            val desiredSourceMs = (track.safeTrimStartMs + (timelinePosMs - windowStart))
                .coerceIn(track.safeTrimStartMs, track.safeTrimEndMs)
            val drift = kotlin.math.abs(musicPlayer.currentPosition - desiredSourceMs)
            if (forceSeek || drift > 220L) {
                musicPlayer.seekTo(desiredSourceMs)
            }
            musicPlayer.playWhenReady = shouldPlay
            if (shouldPlay && !musicPlayer.isPlaying) {
                musicPlayer.play()
            } else if (!shouldPlay && musicPlayer.isPlaying) {
                musicPlayer.pause()
            }
        } else {
            if (musicPlayer.isPlaying || musicPlayer.playWhenReady) {
                musicPlayer.playWhenReady = false
                musicPlayer.pause()
            }
        }
    }

    private fun clipMediaKey(clip: StudioClip): String = "${clip.id}|${clip.sourceUri}"
}
