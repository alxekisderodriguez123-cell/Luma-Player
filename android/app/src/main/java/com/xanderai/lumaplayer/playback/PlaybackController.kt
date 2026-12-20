package com.xanderai.lumaplayer.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.xanderai.lumaplayer.data.model.AudioBlacklistEntry
import com.xanderai.lumaplayer.data.model.AudioTrack
import com.xanderai.lumaplayer.data.model.MediaKind
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.QueueBehavior
import com.xanderai.lumaplayer.data.model.QueueMediaItem
import com.xanderai.lumaplayer.data.model.RepeatMode
import com.xanderai.lumaplayer.data.model.ShuffleConfig
import com.xanderai.lumaplayer.data.model.ShuffleMode
import com.xanderai.lumaplayer.data.model.SleepTimerState
import com.xanderai.lumaplayer.data.model.TrackPlayStats
import com.xanderai.lumaplayer.data.model.VideoItem
import com.xanderai.lumaplayer.data.preferences.LumaPreferences
import com.xanderai.lumaplayer.data.preferences.VideoPlaybackStore
import com.xanderai.lumaplayer.data.repository.AdvancedShuffleEngine
import com.xanderai.lumaplayer.data.repository.LumaRepository
import com.xanderai.lumaplayer.data.repository.ReplayGainHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlaybackController(
    private val context: Context,
    private val repository: LumaRepository,
    private val preferences: LumaPreferences
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaController: MediaController? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var crossfadeJob: Job? = null
    private var sessionRestored = false
    private var targetVolume = 0.85f
    private var crossfadeSeconds = 0
    private var queueBehavior = QueueBehavior.REPLACE_WITH_LIST
    private var resumeOnStart = true
    private var isCrossfadingOut = false
    private var activeVideoSizeBytes = -1L
    private var activeVideoFilePath = ""

    // Expansion state: Advanced Shuffle, ReplayGain, Real Stats Tracking, Audiobook Mode
    private var shuffleConfig = ShuffleConfig()
    private var replayGainEnabled = false
    private var replayGainPreampDb = 0f
    private var currentReplayGainDb: Float? = null
    private var currentReplayGainMultiplier = 1.0f
    private var audiobookModeEnabled = false
    private var audiobookSpeed = 1.0f
    private var latestBlacklist: List<AudioBlacklistEntry> = emptyList()
    private var latestStatsMap: Map<Long, TrackPlayStats> = emptyMap()
    private val sessionPlayedTrackIds = LinkedHashSet<Long>()
    private val recentPlayedTrackIds = ArrayDeque<Long>()
    private val playedAlbumKeys = LinkedHashSet<String>()
    private var trackedPlayMediaId: Long? = null
    private var trackedPlayKind: MediaKind = MediaKind.AUDIO
    private var accumulatedListenMs: Long = 0L
    private var lastPlayingTickElapsedMs: Long = 0L
    private var replayGainJob: Job? = null

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    private val _progressState = MutableStateFlow(PlaybackProgress())
    val progressState: StateFlow<PlaybackProgress> = _progressState.asStateFlow()

    val playerInstance: Player?
        get() = mediaController ?: LumaMediaService.activePlayer

    private fun effectiveVolume(): Float = (targetVolume * currentReplayGainMultiplier).coerceIn(0f, 1f)

    init {
        scope.launch {
            preferences.settingsFlow.collect { settings ->
                crossfadeSeconds = settings.crossfadeSeconds
                queueBehavior = settings.queueBehavior
                resumeOnStart = settings.resumePlaybackOnStart
                shuffleConfig = ShuffleConfig(
                    mode = settings.shuffleMode,
                    avoidRecent = settings.shuffleAvoidRecent,
                    reduceSameArtist = settings.shuffleReduceSameArtist,
                    noRepeatSession = settings.shuffleNoRepeatSession,
                    prioritizeLeastPlayed = settings.shufflePrioritizeLeastPlayed
                )
                val rgChanged = replayGainEnabled != settings.replayGainEnabled ||
                    replayGainPreampDb != settings.replayGainPreampDb
                replayGainEnabled = settings.replayGainEnabled
                replayGainPreampDb = settings.replayGainPreampDb
                audiobookModeEnabled = settings.audiobookModeEnabled
                audiobookSpeed = settings.audiobookSpeed
                _uiState.update { it.copy(activeShuffleMode = settings.shuffleMode) }
                if (rgChanged) {
                    applyReplayGainMultiplierForCurrent()
                }
            }
        }
        scope.launch {
            repository.blacklistFlow.collect { latestBlacklist = it }
        }
        scope.launch {
            repository.trackStatsMapFlow.collect { latestStatsMap = it }
        }
        // Keep queue/current artwork URI and non-playing Media3 items in sync as background ID3 extraction completes
        scope.launch {
            repository.audioTracks.collect { tracks ->
                if (tracks.isEmpty()) return@collect
                val currentSnapshot = _uiState.value
                if (currentSnapshot.queue.isEmpty() && currentSnapshot.currentMediaId == null) return@collect
                val trackMap = tracks.associateBy { it.id }
                var changedQueueForController: List<QueueMediaItem>? = null
                _uiState.update { state ->
                    var changed = false
                    val updatedQueue = state.queue.map { q ->
                        if (q.kind == MediaKind.AUDIO) {
                            val t = trackMap[q.mediaId]
                            if (t != null && (t.albumArtUri != q.artUri || t.title != q.title || t.artist != q.subtitle || t.album != q.album)) {
                                changed = true
                                q.copy(artUri = t.albumArtUri, title = t.title, subtitle = t.artist, album = t.album)
                            } else q
                        } else q
                    }
                    if (changed) changedQueueForController = updatedQueue
                    val currentT = state.currentMediaId?.let { trackMap[it] }
                    val newArt = if (state.currentKind == MediaKind.AUDIO && currentT != null) currentT.albumArtUri else state.currentArtUri
                    val newTitle = if (state.currentKind == MediaKind.AUDIO && currentT != null) currentT.title else state.currentTitle
                    val newSub = if (state.currentKind == MediaKind.AUDIO && currentT != null) currentT.artist else state.currentSubtitle
                    if (!changed && newArt == state.currentArtUri && newTitle == state.currentTitle && newSub == state.currentSubtitle) {
                        state
                    } else {
                        state.copy(
                            queue = if (changed) updatedQueue else state.queue,
                            currentArtUri = newArt,
                            currentTitle = newTitle,
                            currentSubtitle = newSub
                        )
                    }
                }
                val controller = mediaController
                val syncedList = changedQueueForController
                if (controller != null && syncedList != null) {
                    val activeIdx = controller.currentMediaItemIndex
                    syncedList.forEachIndexed { idx, qItem ->
                        if (idx != activeIdx && idx in 0 until controller.mediaItemCount) {
                            val existingArt = controller.getMediaItemAt(idx).mediaMetadata.artworkUri
                            if (existingArt != qItem.artUri) {
                                controller.replaceMediaItem(idx, qItem.toMediaItem())
                            }
                        }
                    }
                }
            }
        }
    }

    fun connect() {
        if (mediaController != null) return
        scope.launch {
            runCatching {
                val token = SessionToken(context, ComponentName(context, LumaMediaService::class.java))
                val controller = MediaController.Builder(context, token)
                    .setListener(object : MediaController.Listener {
                        override fun onDisconnected(controller: MediaController) {
                            if (mediaController === controller) {
                                mediaController = null
                            }
                            _uiState.update {
                                it.copy(isPlaying = false, hasActivePlaybackSession = false)
                            }
                        }
                    })
                    .buildAsync()
                    .await()
                mediaController = controller
                attachListener(controller)
                restoreLastSessionIfNeeded(controller)
                startProgressLoop()
            }
        }
    }

    private fun attachListener(player: Player) {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                val now = android.os.SystemClock.elapsedRealtime()
                if (isPlaying) {
                    lastPlayingTickElapsedMs = now
                } else {
                    accumulateCurrentListenTime(now)
                    lastPlayingTickElapsedMs = 0L
                    saveCurrentAudioPositionIfNeeded()
                }
                syncFromPlayer(player)
                persistSessionSnapshot()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    flushTrackedPlayEvent()
                    if (_uiState.value.currentKind == MediaKind.VIDEO) {
                        _uiState.value.currentMediaId?.let { vid ->
                            VideoPlaybackStore.clearVideoPosition(context, vid)
                        }
                    } else if (_uiState.value.currentKind == MediaKind.AUDIO) {
                        _uiState.value.currentMediaId?.let { tid ->
                            scope.launch {
                                repository.saveAudioResumePosition(tid, 0L, _uiState.value.durationMs)
                            }
                        }
                    }
                }
                syncFromPlayer(player)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                flushTrackedPlayEvent()
                isCrossfadingOut = false
                if (crossfadeSeconds > 0 && player.isPlaying) {
                    runFadeIn(player, (crossfadeSeconds * 500L).coerceAtMost(2500L))
                } else {
                    player.volume = effectiveVolume()
                }
                syncFromPlayer(player)
                val current = _uiState.value
                current.currentMediaId?.let { id ->
                    startTrackingPlayEvent(id, current.currentKind, player.isPlaying)
                    if (current.currentKind == MediaKind.AUDIO) {
                        sessionPlayedTrackIds.add(id)
                        recentPlayedTrackIds.remove(id)
                        recentPlayedTrackIds.addFirst(id)
                        while (recentPlayedTrackIds.size > 40) recentPlayedTrackIds.removeLast()
                        refreshReplayGainForTrackId(id)
                    } else {
                        currentReplayGainDb = null
                        currentReplayGainMultiplier = 1.0f
                    }
                    scope.launch {
                        repository.recordPlay(id, current.currentKind)
                    }
                }
                persistSessionSnapshot()
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                _uiState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                _uiState.update { it.copy(repeatMode = fromMedia3Repeat(repeatMode)) }
            }
        })
        syncFromPlayer(player)
    }

    private suspend fun restoreLastSessionIfNeeded(player: Player) {
        if (sessionRestored) return
        sessionRestored = true
        if (player.mediaItemCount > 0) return

        val savedQueue = repository.loadSavedQueue()
        val savedSession = preferences.sessionFlow.first()
        targetVolume = savedSession.volume
        player.volume = savedSession.volume
        player.shuffleModeEnabled = savedSession.shuffleEnabled
        player.repeatMode = toMedia3Repeat(savedSession.repeatMode)

        if (savedQueue.isNotEmpty() && resumeOnStart) {
            val idx = savedSession.lastQueueIndex.coerceIn(0, savedQueue.lastIndex)
            val mediaItems = savedQueue.map { it.toMediaItem() }
            player.setMediaItems(mediaItems, idx, savedSession.lastPositionMs.coerceAtLeast(0L))
            player.prepare()
            player.playWhenReady = false
            _uiState.update {
                it.copy(
                    queue = savedQueue,
                    currentQueueIndex = idx,
                    shuffleEnabled = savedSession.shuffleEnabled,
                    repeatMode = savedSession.repeatMode,
                    volume = savedSession.volume
                )
            }
            syncFromPlayer(player)
        }
    }

    fun playTracks(tracks: List<AudioTrack>, startIndex: Int = 0) {
        if (tracks.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, tracks.lastIndex)
        if (queueBehavior == QueueBehavior.PLAY_NEXT_SINGLE && _uiState.value.queue.isNotEmpty()) {
            val chosen = tracks[safeIdx]
            enqueueNext(chosen)
            val nextIndex = (_uiState.value.currentQueueIndex + 1).coerceIn(0, _uiState.value.queue.lastIndex)
            jumpToQueueIndex(nextIndex)
            return
        }
        // Respect audiobook speed when audiobook mode is enabled; otherwise default speed
        mediaController?.playbackParameters = if (audiobookModeEnabled) {
            PlaybackParameters(audiobookSpeed.coerceIn(0.5f, 2.5f))
        } else {
            PlaybackParameters.DEFAULT
        }
        activeVideoSizeBytes = -1L
        activeVideoFilePath = ""
        val chosenTrack = tracks[safeIdx]
        val items = tracks.map { it.toQueueItem() }
        if (audiobookModeEnabled) {
            scope.launch {
                val resumeMs = repository.getSavedAudioResumePosition(chosenTrack.id)
                playQueueItems(items, safeIdx, startPositionMs = resumeMs)
            }
        } else {
            playQueueItems(items, safeIdx)
        }
    }

    fun playSmartShuffle(sourceTracks: List<AudioTrack>) {
        if (sourceTracks.isEmpty()) return
        val effectiveConfig = shuffleConfig.copy(mode = ShuffleMode.SMART)
        val shuffled = AdvancedShuffleEngine.buildSmartShuffledList(
            sourceTracks = sourceTracks,
            config = effectiveConfig,
            statsByTrackId = latestStatsMap,
            recentPlayedIds = recentPlayedTrackIds.toList(),
            sessionPlayedIds = sessionPlayedTrackIds,
            blacklist = latestBlacklist
        )
        if (shuffled.isEmpty()) return
        mediaController?.shuffleModeEnabled = false
        _uiState.update { it.copy(activeShuffleMode = ShuffleMode.SMART, shuffleEnabled = true) }
        playTracks(shuffled, 0)
    }

    fun playAlbumShuffle(sourceTracks: List<AudioTrack>) {
        if (sourceTracks.isEmpty()) return
        val (queueTracks, albumOrder) = AdvancedShuffleEngine.buildAlbumShuffledQueue(
            sourceTracks = sourceTracks,
            blacklist = latestBlacklist,
            playedAlbumKeys = playedAlbumKeys
        )
        if (queueTracks.isEmpty()) return
        albumOrder.firstOrNull()?.let { playedAlbumKeys.add(it) }
        if (playedAlbumKeys.size >= albumOrder.size) playedAlbumKeys.clear()
        mediaController?.shuffleModeEnabled = false
        _uiState.update { it.copy(activeShuffleMode = ShuffleMode.ALBUM, shuffleEnabled = true) }
        playTracks(queueTracks, 0)
    }

    fun shuffleCurrentQueueNow() {
        val currentQueue = _uiState.value.queue
        if (currentQueue.size <= 1) return
        val allTracksMap = repository.audioTracks.value.associateBy { it.id }
        val activeIdx = _uiState.value.currentQueueIndex.coerceIn(0, currentQueue.lastIndex)
        val activeItem = currentQueue[activeIdx]
        val otherAudioTracks = currentQueue.filterIndexed { idx, item ->
            idx != activeIdx && item.kind == MediaKind.AUDIO
        }.mapNotNull { allTracksMap[it.mediaId] }

        if (otherAudioTracks.isEmpty()) return
        val shuffledTail = when (shuffleConfig.mode) {
            ShuffleMode.ALBUM -> AdvancedShuffleEngine.buildAlbumShuffledQueue(
                sourceTracks = otherAudioTracks,
                blacklist = latestBlacklist,
                playedAlbumKeys = playedAlbumKeys
            ).first
            ShuffleMode.STANDARD -> AdvancedShuffleEngine.filterBlacklisted(otherAudioTracks, latestBlacklist).shuffled()
            ShuffleMode.SMART -> AdvancedShuffleEngine.buildSmartShuffledList(
                sourceTracks = otherAudioTracks,
                config = shuffleConfig,
                statsByTrackId = latestStatsMap,
                recentPlayedIds = recentPlayedTrackIds.toList(),
                sessionPlayedIds = sessionPlayedTrackIds,
                blacklist = latestBlacklist
            )
        }
        val finalQueue = listOf(activeItem) + shuffledTail.map { it.toQueueItem() }
        val posMs = mediaController?.currentPosition ?: _progressState.value.positionMs
        playQueueItems(finalQueue, 0, startPositionMs = posMs)
    }

    fun resumeAudioFromSavedPosition(track: AudioTrack) {
        scope.launch {
            val savedMs = repository.getSavedAudioResumePosition(track.id)
            playQueueItems(listOf(track.toQueueItem()), 0, startPositionMs = savedMs)
        }
    }

    fun playVideo(video: VideoItem) {
        activeVideoSizeBytes = video.sizeBytes
        activeVideoFilePath = video.filePath
        val resumeMs = VideoPlaybackStore.getResumePosition(context, video)
        val item = video.toQueueItem()
        playQueueItems(listOf(item), 0, startPositionMs = resumeMs)
        _uiState.update { it.copy(videoMinimizedToAudio = false) }
    }

    fun playQueueItems(items: List<QueueMediaItem>, startIndex: Int = 0, startPositionMs: Long = 0L) {
        if (items.isEmpty()) return
        val controller = mediaController ?: run {
            connect()
            return
        }
        val safeIdx = startIndex.coerceIn(0, items.lastIndex)
        val mediaItems = items.map { it.toMediaItem() }
        controller.setMediaItems(mediaItems, safeIdx, startPositionMs.coerceAtLeast(0L))
        controller.prepare()
        controller.volume = effectiveVolume()
        controller.play()

        _uiState.update {
            it.copy(
                queue = items,
                currentQueueIndex = safeIdx,
                videoMinimizedToAudio = false
            )
        }
        scope.launch {
            repository.saveQueue(items)
            repository.recordPlay(items[safeIdx].mediaId, items[safeIdx].kind)
        }
        syncFromPlayer(controller)
    }

    fun enqueueNext(track: AudioTrack) {
        val controller = mediaController ?: return
        val item = track.toQueueItem()
        val currentQueue = _uiState.value.queue.toMutableList()
        if (currentQueue.isEmpty()) {
            playQueueItems(listOf(item), 0)
            return
        }
        val insertIdx = (_uiState.value.currentQueueIndex + 1).coerceIn(0, currentQueue.size)
        currentQueue.add(insertIdx, item)
        controller.addMediaItem(insertIdx, item.toMediaItem())
        _uiState.update { it.copy(queue = currentQueue) }
        scope.launch { repository.saveQueue(currentQueue) }
    }

    fun enqueueAtEnd(track: AudioTrack) {
        val controller = mediaController ?: return
        val item = track.toQueueItem()
        val currentQueue = _uiState.value.queue.toMutableList()
        if (currentQueue.isEmpty()) {
            playQueueItems(listOf(item), 0)
            return
        }
        currentQueue.add(item)
        controller.addMediaItem(item.toMediaItem())
        _uiState.update { it.copy(queue = currentQueue) }
        scope.launch { repository.saveQueue(currentQueue) }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val controller = mediaController ?: return
        val currentQueue = _uiState.value.queue.toMutableList()
        if (fromIndex !in currentQueue.indices || toIndex !in currentQueue.indices || fromIndex == toIndex) return
        val moved = currentQueue.removeAt(fromIndex)
        currentQueue.add(toIndex, moved)
        controller.moveMediaItem(fromIndex, toIndex)
        _uiState.update {
            it.copy(
                queue = currentQueue,
                currentQueueIndex = controller.currentMediaItemIndex
            )
        }
        scope.launch { repository.saveQueue(currentQueue) }
    }

    fun removeQueueItem(index: Int) {
        val controller = mediaController ?: return
        val currentQueue = _uiState.value.queue.toMutableList()
        if (index !in currentQueue.indices) return
        currentQueue.removeAt(index)
        controller.removeMediaItem(index)
        _uiState.update {
            it.copy(
                queue = currentQueue,
                currentQueueIndex = controller.currentMediaItemIndex
            )
        }
        scope.launch { repository.saveQueue(currentQueue) }
    }

    fun clearQueue() {
        val controller = mediaController ?: return
        controller.clearMediaItems()
        currentReplayGainDb = null
        controller.volume = effectiveVolume()
        _progressState.value = PlaybackProgress()
        _uiState.update {
            it.copy(
                queue = emptyList(),
                currentQueueIndex = -1,
                currentMediaId = null,
                currentTitle = "",
                currentSubtitle = "",
                currentReplayGainDb = null,
                isPlaying = false,
                hasActivePlaybackSession = false,
                positionMs = 0L,
                durationMs = 0L
            )
        }
        scope.launch { repository.saveQueue(emptyList()) }
    }

    fun onTrackPermanentlyDeleted(trackId: Long) {
        val controller = mediaController
        val currentState = _uiState.value
        val mutableQueue = currentState.queue.toMutableList()
        val matchingIndices = mutableQueue.indices.filter { idx ->
            val q = mutableQueue[idx]
            q.kind == MediaKind.AUDIO && q.mediaId == trackId
        }
        if (matchingIndices.isEmpty() && currentState.currentMediaId != trackId) return

        val wasPlaying = controller?.isPlaying == true || currentState.isPlaying
        val activeIdx = controller?.currentMediaItemIndex ?: currentState.currentQueueIndex
        val removingCurrent = activeIdx in matchingIndices || currentState.currentMediaId == trackId

        matchingIndices.sortedDescending().forEach { idx ->
            mutableQueue.removeAt(idx)
            if (controller != null && idx in 0 until controller.mediaItemCount) {
                controller.removeMediaItem(idx)
            }
        }

        if (mutableQueue.isEmpty() || (controller != null && controller.mediaItemCount == 0)) {
            controller?.stop()
            controller?.clearMediaItems()
            _progressState.value = PlaybackProgress()
            _uiState.update {
                it.copy(
                    queue = emptyList(),
                    currentQueueIndex = -1,
                    currentMediaId = null,
                    currentTitle = "",
                    currentSubtitle = "",
                    currentArtUri = null,
                    currentContentUri = null,
                    isPlaying = false,
                    hasActivePlaybackSession = false,
                    positionMs = 0L,
                    durationMs = 0L
                )
            }
            scope.launch { repository.saveQueue(emptyList()) }
            return
        }

        val targetIdx = if (removingCurrent) {
            activeIdx.coerceIn(0, mutableQueue.lastIndex)
        } else {
            (controller?.currentMediaItemIndex ?: 0).coerceIn(0, mutableQueue.lastIndex)
        }

        if (controller != null && removingCurrent && targetIdx in 0 until controller.mediaItemCount) {
            controller.seekToDefaultPosition(targetIdx)
            controller.prepare()
            if (wasPlaying) {
                controller.volume = targetVolume
                controller.play()
            } else {
                controller.pause()
            }
        }

        val nextActive = mutableQueue.getOrNull(targetIdx)
        _uiState.update {
            it.copy(
                queue = mutableQueue,
                currentQueueIndex = targetIdx,
                currentMediaId = nextActive?.mediaId,
                currentKind = nextActive?.kind ?: MediaKind.AUDIO,
                currentTitle = nextActive?.title.orEmpty(),
                currentSubtitle = nextActive?.subtitle.orEmpty(),
                currentArtUri = nextActive?.artUri,
                currentContentUri = nextActive?.contentUri,
                isPlaying = controller?.isPlaying ?: (wasPlaying && removingCurrent),
                durationMs = nextActive?.durationMs ?: 0L,
                positionMs = if (removingCurrent) 0L else (controller?.currentPosition ?: it.positionMs)
            )
        }
        if (controller != null) {
            syncFromPlayer(controller)
        }
        scope.launch {
            repository.saveQueue(mutableQueue)
            persistSessionSnapshot()
        }
    }

    fun jumpToQueueIndex(index: Int) {
        val controller = mediaController ?: return
        if (index !in 0 until controller.mediaItemCount) return
        controller.seekToDefaultPosition(index)
        controller.volume = targetVolume
        controller.play()
        syncFromPlayer(controller)
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.volume = targetVolume
            controller.play()
        }
    }

    /**
     * Pauses local Media3 playback before external embedded playback (YouTube),
     * keeping queue, current track, playback position, and saved session intact.
     */
    fun pauseForExternalPlayback() {
        val controller = mediaController
        if (controller != null && controller.isPlaying) {
            controller.pause()
        } else {
            LumaMediaService.activePlayer?.let { active ->
                if (active.isPlaying) active.pause()
            }
        }
        persistSessionSnapshot()
    }

    fun seekNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        }
    }

    fun seekPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else {
            controller.seekTo(0L)
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        val clampedPos = positionMs.coerceAtLeast(0L)
        controller.seekTo(clampedPos)
        val dur = controller.duration.takeIf { it > 0 } ?: _progressState.value.durationMs
        _progressState.value = PlaybackProgress(positionMs = clampedPos, durationMs = dur.coerceAtLeast(0L))
    }

    fun seekBy(deltaMs: Long) {
        val controller = mediaController ?: return
        val dur = controller.duration.takeIf { it > 0 } ?: Long.MAX_VALUE
        val target = (controller.currentPosition + deltaMs).coerceIn(0L, dur)
        seekTo(target)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        targetVolume = clamped
        mediaController?.volume = effectiveVolume()
        _uiState.update { it.copy(volume = clamped) }
        persistSessionSnapshot()
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        val nextEnabled = !(_uiState.value.shuffleEnabled)
        if (nextEnabled && shuffleConfig.mode != ShuffleMode.STANDARD && _uiState.value.queue.size > 1) {
            controller.shuffleModeEnabled = false
            _uiState.update { it.copy(shuffleEnabled = true, activeShuffleMode = shuffleConfig.mode) }
            shuffleCurrentQueueNow()
        } else {
            controller.shuffleModeEnabled = nextEnabled
            _uiState.update {
                it.copy(
                    shuffleEnabled = controller.shuffleModeEnabled,
                    activeShuffleMode = if (nextEnabled) ShuffleMode.STANDARD else shuffleConfig.mode
                )
            }
        }
        persistSessionSnapshot()
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        val next = when (_uiState.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        controller.repeatMode = toMedia3Repeat(next)
        _uiState.update { it.copy(repeatMode = next) }
        persistSessionSnapshot()
    }

    fun setVideoMinimizedToAudio(minimized: Boolean) {
        _uiState.update { it.copy(videoMinimizedToAudio = minimized) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.25f, 3.0f)
        val params = PlaybackParameters(clamped)
        mediaController?.playbackParameters = params
        LumaMediaService.activePlayer?.let { active ->
            if (active !== mediaController) active.playbackParameters = params
        }
    }

    fun saveCurrentVideoPosition() {
        val s = _uiState.value
        if (s.currentKind != MediaKind.VIDEO) return
        val id = s.currentMediaId ?: return
        val pos = mediaController?.currentPosition ?: _progressState.value.positionMs
        val dur = (mediaController?.duration?.takeIf { it > 0L } ?: _progressState.value.durationMs).coerceAtLeast(0L)
        if (dur > 0L) {
            VideoPlaybackStore.saveVideoPosition(
                context = context,
                videoId = id,
                positionMs = pos.coerceAtLeast(0L),
                durationMs = dur,
                sizeBytes = activeVideoSizeBytes,
                filePath = activeVideoFilePath
            )
        }
    }

    fun clearVideoPosition(videoId: Long) {
        VideoPlaybackStore.clearVideoPosition(context, videoId)
    }

    fun pauseVideoOnExit() {
        val controller = mediaController
        if (_uiState.value.currentKind == MediaKind.VIDEO) {
            saveCurrentVideoPosition()
            if (controller != null && controller.isPlaying) {
                controller.pause()
            } else {
                LumaMediaService.activePlayer?.let { active ->
                    if (active.isPlaying) active.pause()
                }
            }
            _uiState.update {
                it.copy(
                    videoMinimizedToAudio = false,
                    isPlaying = false,
                    hasActivePlaybackSession = false
                )
            }
            persistSessionSnapshot()
        }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _uiState.update { it.copy(sleepTimer = SleepTimerState()) }
            return
        }
        var remaining = minutes * 60L
        _uiState.update {
            it.copy(
                sleepTimer = SleepTimerState(
                    active = true,
                    totalMinutes = minutes,
                    remainingSeconds = remaining
                )
            )
        }
        sleepTimerJob = scope.launch {
            while (isActive && remaining > 0L) {
                delay(1000L)
                remaining--
                _uiState.update {
                    it.copy(
                        sleepTimer = it.sleepTimer.copy(
                            active = true,
                            remainingSeconds = remaining
                        )
                    )
                }
            }
            if (remaining <= 0L) {
                mediaController?.pause()
                _uiState.update { it.copy(sleepTimer = SleepTimerState()) }
            }
        }
    }

    private fun runFadeIn(player: Player, durationMs: Long) {
        crossfadeJob?.cancel()
        crossfadeJob = scope.launch {
            val steps = 12
            val stepDelay = (durationMs / steps).coerceAtLeast(25L)
            for (i in 1..steps) {
                if (!player.isPlaying) break
                player.volume = effectiveVolume() * (i.toFloat() / steps)
                delay(stepDelay)
            }
            player.volume = effectiveVolume()
        }
    }

    private fun startTrackingPlayEvent(mediaId: Long, kind: MediaKind, isPlayingNow: Boolean) {
        trackedPlayMediaId = mediaId
        trackedPlayKind = kind
        accumulatedListenMs = 0L
        lastPlayingTickElapsedMs = if (isPlayingNow) android.os.SystemClock.elapsedRealtime() else 0L
    }

    private fun accumulateCurrentListenTime(nowElapsedMs: Long) {
        if (lastPlayingTickElapsedMs > 0L) {
            val delta = (nowElapsedMs - lastPlayingTickElapsedMs).coerceIn(0L, 120_000L)
            accumulatedListenMs += delta
            lastPlayingTickElapsedMs = nowElapsedMs
        }
    }

    private fun flushTrackedPlayEvent() {
        val mediaId = trackedPlayMediaId ?: return
        val now = android.os.SystemClock.elapsedRealtime()
        accumulateCurrentListenTime(now)
        val listened = accumulatedListenMs
        val kind = trackedPlayKind
        trackedPlayMediaId = null
        accumulatedListenMs = 0L
        lastPlayingTickElapsedMs = 0L
        if (listened >= 3000L) {
            val track = repository.audioTracks.value.find { it.id == mediaId }
            scope.launch {
                repository.recordLocalPlayEvent(track, mediaId, kind, listened)
            }
        }
    }

    private fun saveCurrentAudioPositionIfNeeded() {
        if (!audiobookModeEnabled) return
        val s = _uiState.value
        if (s.currentKind != MediaKind.AUDIO) return
        val id = s.currentMediaId ?: return
        val pos = mediaController?.currentPosition ?: _progressState.value.positionMs
        val dur = (mediaController?.duration?.takeIf { it > 0L } ?: _progressState.value.durationMs).coerceAtLeast(0L)
        if (dur > 0L) {
            scope.launch { repository.saveAudioResumePosition(id, pos, dur) }
        }
    }

    private fun refreshReplayGainForTrackId(trackId: Long) {
        replayGainJob?.cancel()
        val track = repository.audioTracks.value.find { it.id == trackId }
        if (track == null || !replayGainEnabled) {
            currentReplayGainDb = null
            currentReplayGainMultiplier = 1.0f
            _uiState.update { it.copy(currentReplayGainDb = null) }
            mediaController?.volume = effectiveVolume()
            return
        }
        replayGainJob = scope.launch {
            val gainDb = repository.readReplayGainDb(track)
            if (_uiState.value.currentMediaId == trackId) {
                currentReplayGainDb = gainDb
                currentReplayGainMultiplier = ReplayGainHelper.computeMultiplier(
                    gainDb = gainDb,
                    preampDb = replayGainPreampDb,
                    enabled = replayGainEnabled
                )
                _uiState.update { it.copy(currentReplayGainDb = gainDb) }
                if (!isCrossfadingOut) {
                    mediaController?.volume = effectiveVolume()
                }
            }
        }
    }

    private fun applyReplayGainMultiplierForCurrent() {
        val currentId = _uiState.value.currentMediaId
        if (!replayGainEnabled || currentId == null || _uiState.value.currentKind != MediaKind.AUDIO) {
            currentReplayGainMultiplier = 1.0f
            mediaController?.volume = effectiveVolume()
            return
        }
        refreshReplayGainForTrackId(currentId)
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            var tickCount = 0
            while (isActive) {
                mediaController?.let { p ->
                    val dur = (p.duration.takeIf { it > 0 } ?: _uiState.value.durationMs).coerceAtLeast(0L)
                    val pos = p.currentPosition.coerceAtLeast(0L)
                    val playing = p.isPlaying
                    val activeSession = computeMedia3ActiveSessionPlaying(p)
                    val queueIdx = p.currentMediaItemIndex

                    // Apply configured crossfade tail near end of audio track
                    if (crossfadeSeconds > 0 && playing && dur > 5000L && p.hasNextMediaItem() &&
                        _uiState.value.currentKind == MediaKind.AUDIO
                    ) {
                        val fadeWindowMs = crossfadeSeconds * 1000L
                        val remainingMs = dur - pos
                        if (remainingMs in 1..fadeWindowMs) {
                            isCrossfadingOut = true
                            val factor = (remainingMs.toFloat() / fadeWindowMs.toFloat()).coerceIn(0.05f, 1f)
                            p.volume = effectiveVolume() * factor
                        } else if (isCrossfadingOut) {
                            isCrossfadingOut = false
                            p.volume = effectiveVolume()
                        }
                    }

                    val prevProgress = _progressState.value
                    if (prevProgress.positionMs != pos || prevProgress.durationMs != dur) {
                        _progressState.value = PlaybackProgress(positionMs = pos, durationMs = dur)
                    }

                    val currentState = _uiState.value
                    if (currentState.isPlaying != playing ||
                        currentState.hasActivePlaybackSession != activeSession ||
                        currentState.durationMs != dur ||
                        currentState.currentQueueIndex != queueIdx
                    ) {
                        _uiState.update {
                            it.copy(
                                isPlaying = playing,
                                hasActivePlaybackSession = activeSession,
                                durationMs = dur,
                                currentQueueIndex = queueIdx
                            )
                        }
                    }

                    tickCount++
                    if (tickCount % 10 == 0 && playing) {
                        persistSessionSnapshot()
                    }
                }
                delay(200L)
            }
        }
    }

    private fun computeMedia3ActiveSessionPlaying(player: Player): Boolean {
        val state = player.playbackState
        val hasItem = player.currentMediaItem != null && player.mediaItemCount > 0
        val notStoppedOrEnded = state != Player.STATE_IDLE && state != Player.STATE_ENDED
        val activeTransport = player.isPlaying || (
            state == Player.STATE_BUFFERING &&
                player.playWhenReady &&
                player.playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE
        )
        return hasItem && notStoppedOrEnded && activeTransport
    }

    private fun syncFromPlayer(player: Player) {
        val currentItem = player.currentMediaItem
        val extras = currentItem?.mediaMetadata?.extras
        val mediaId = currentItem?.mediaId?.toLongOrNull()
        val kindStr = extras?.getString("kind") ?: MediaKind.AUDIO.name
        val kind = runCatching { MediaKind.valueOf(kindStr) }.getOrDefault(MediaKind.AUDIO)
        val queueItem = _uiState.value.queue.getOrNull(player.currentMediaItemIndex)
        val pos = player.currentPosition.coerceAtLeast(0L)
        val dur = (player.duration.takeIf { it > 0 } ?: queueItem?.durationMs ?: 0L).coerceAtLeast(0L)
        val activeSession = computeMedia3ActiveSessionPlaying(player)

        _progressState.value = PlaybackProgress(positionMs = pos, durationMs = dur)

        _uiState.update { state ->
            state.copy(
                currentMediaId = mediaId ?: queueItem?.mediaId,
                currentKind = kind,
                currentTitle = currentItem?.mediaMetadata?.title?.toString()
                    ?: queueItem?.title ?: "",
                currentSubtitle = currentItem?.mediaMetadata?.artist?.toString()
                    ?: queueItem?.subtitle ?: "",
                currentArtUri = currentItem?.mediaMetadata?.artworkUri ?: queueItem?.artUri,
                currentContentUri = currentItem?.localConfiguration?.uri ?: queueItem?.contentUri,
                isPlaying = player.isPlaying,
                hasActivePlaybackSession = activeSession,
                positionMs = pos,
                durationMs = dur,
                currentQueueIndex = player.currentMediaItemIndex,
                shuffleEnabled = player.shuffleModeEnabled,
                repeatMode = fromMedia3Repeat(player.repeatMode),
                volume = targetVolume,
                currentReplayGainDb = currentReplayGainDb
            )
        }
    }

    private fun persistSessionSnapshot() {
        val s = _uiState.value
        val id = s.currentMediaId ?: return
        val pos = _progressState.value.positionMs
        if (s.currentKind == MediaKind.VIDEO) {
            val dur = _progressState.value.durationMs.coerceAtLeast(s.durationMs)
            if (dur > 0L) {
                VideoPlaybackStore.saveVideoPosition(
                    context = context,
                    videoId = id,
                    positionMs = pos.coerceAtLeast(0L),
                    durationMs = dur,
                    sizeBytes = activeVideoSizeBytes,
                    filePath = activeVideoFilePath
                )
            }
        }
        scope.launch {
            preferences.saveSession(
                mediaId = id,
                positionMs = pos,
                queueIndex = s.currentQueueIndex.coerceAtLeast(0),
                shuffle = s.shuffleEnabled,
                repeat = s.repeatMode,
                volume = targetVolume
            )
        }
    }

    private fun toMedia3Repeat(mode: RepeatMode): Int = when (mode) {
        RepeatMode.OFF -> Player.REPEAT_MODE_OFF
        RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        RepeatMode.ONE -> Player.REPEAT_MODE_ONE
    }

    private fun fromMedia3Repeat(mode: Int): RepeatMode = when (mode) {
        Player.REPEAT_MODE_ALL -> RepeatMode.ALL
        Player.REPEAT_MODE_ONE -> RepeatMode.ONE
        else -> RepeatMode.OFF
    }

    private fun AudioTrack.toQueueItem(): QueueMediaItem = QueueMediaItem(
        mediaId = id,
        kind = MediaKind.AUDIO,
        title = title,
        subtitle = artist,
        durationMs = durationMs,
        contentUri = contentUri,
        artUri = albumArtUri,
        album = album
    )

    private fun VideoItem.toQueueItem(): QueueMediaItem = QueueMediaItem(
        mediaId = id,
        kind = MediaKind.VIDEO,
        title = title,
        subtitle = "$folderName · Vídeo",
        durationMs = durationMs,
        contentUri = contentUri,
        artUri = contentUri,
        album = folderName
    )

    private fun QueueMediaItem.toMediaItem(): MediaItem {
        val extras = Bundle().apply { putString("kind", kind.name) }
        val meta = MediaMetadata.Builder()
            .setTitle(title)
            .setDisplayTitle(title)
            .setArtist(subtitle)
            .setSubtitle(subtitle)
            .setAlbumTitle(album.takeIf { it.isNotBlank() })
            .setArtworkUri(artUri)
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId(mediaId.toString())
            .setUri(contentUri)
            .setMediaMetadata(meta)
            .build()
    }
}
