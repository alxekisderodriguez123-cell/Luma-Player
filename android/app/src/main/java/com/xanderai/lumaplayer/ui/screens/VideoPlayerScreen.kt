package com.xanderai.lumaplayer.ui.screens

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.TrackOption
import com.xanderai.lumaplayer.data.model.VideoGestureAction
import com.xanderai.lumaplayer.data.model.VideoGestureConfig
import com.xanderai.lumaplayer.data.model.VideoResizeOption
import com.xanderai.lumaplayer.data.preferences.SavedExternalSubtitle
import com.xanderai.lumaplayer.data.preferences.VideoPlaybackStore
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private enum class VideoHudType { NONE, BRIGHTNESS, VOLUME, SEEK, INFO }
private enum class VideoPanelType { NONE, SPEED, AUDIO, SUBTITLES, GESTURES }

private val VIDEO_SPEED_PRESETS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    player: Player?,
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    onBack: () -> Unit,
    onMinimizeToAudio: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit = { speed -> player?.setPlaybackSpeed(speed) },
    onSaveVideoPosition: () -> Unit = {},
    resizeOption: VideoResizeOption = VideoResizeOption.FIT,
    onCycleResizeOption: () -> Unit = {},
    isInPipMode: Boolean = false,
    onEnterPip: () -> Unit = {},
    continueAudioInBackground: Boolean = false,
    onPauseAndBack: () -> Unit = onBack,
    onEditInStudio: (() -> Unit)? = null,
    onConvertToMp3: (() -> Unit)? = null
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val activeVideoId = playbackState.currentMediaId ?: -1L

    var controlsVisible by remember { mutableStateOf(true) }
    var isLandscape by remember { mutableStateOf(false) }
    var showVolumeSlider by remember { mutableStateOf(false) }
    var activePanel by remember { mutableStateOf(VideoPanelType.NONE) }

    // Playback speed state synced with player
    var playbackSpeed by remember(activeVideoId) {
        mutableFloatStateOf(player?.playbackParameters?.speed ?: 1.0f)
    }

    // Audio & embedded subtitle tracks from Media3
    var audioTrackOptions by remember(activeVideoId) { mutableStateOf<List<TrackOption>>(emptyList()) }
    var textTrackOptions by remember(activeVideoId) { mutableStateOf<List<TrackOption>>(emptyList()) }
    var currentTracksSnapshot by remember(activeVideoId) { mutableStateOf(player?.currentTracks ?: Tracks.EMPTY) }

    // External subtitle & real-time sync state
    var savedExternalSub by remember(activeVideoId) {
        mutableStateOf(
            if (activeVideoId > 0L) VideoPlaybackStore.getExternalSubtitle(context, activeVideoId) else null
        )
    }
    var externalCues by remember(activeVideoId) { mutableStateOf<List<SubtitleCue>>(emptyList()) }
    var externalSubActive by remember(activeVideoId) { mutableStateOf(false) }
    var subtitleOffsetMs by remember(activeVideoId) {
        mutableLongStateOf(
            if (activeVideoId > 0L) VideoPlaybackStore.getSubtitleOffsetMs(context, activeVideoId) else 0L
        )
    }
    var embeddedCueHistory by remember(activeVideoId) {
        mutableStateOf<List<Pair<Long, String>>>(emptyList())
    }
    var lastEmbeddedPosMs by remember(activeVideoId) { mutableLongStateOf(0L) }
    var subtitleError by remember(activeVideoId) { mutableStateOf<String?>(null) }

    // Gesture config persisted locally
    var gestureConfig by remember { mutableStateOf(VideoPlaybackStore.getGestureConfig(context)) }

    // Double-tap visual overlay state
    var doubleTapSide by remember { mutableIntStateOf(0) } // -1 = left, +1 = right
    var doubleTapLabel by remember { mutableStateOf("") }
    var doubleTapCounter by remember { mutableIntStateOf(0) }

    // Interactive HUD state for brightness, volume, horizontal seek, transient info
    var activeHud by remember { mutableStateOf(VideoHudType.NONE) }
    var hudInfoText by remember { mutableStateOf("") }
    var hudClearToken by remember { mutableIntStateOf(0) }
    var brightnessLevel by remember {
        mutableFloatStateOf(
            activity?.window?.attributes?.screenBrightness?.takeIf { it in 0.05f..1f } ?: 0.55f
        )
    }
    var volumeLevel by remember(playbackState.volume) { mutableFloatStateOf(playbackState.volume) }
    var previewSeekMs by remember { mutableLongStateOf(0L) }
    var previewDurationMs by remember { mutableLongStateOf(0L) }
    var resumeBadgeShownForId by remember { mutableLongStateOf(-1L) }

    val progress by progressFlow.collectAsState()
    val latestProgress by rememberUpdatedState(progress)
    val latestDurationMs by rememberUpdatedState(
        (progress.durationMs.takeIf { it > 0L } ?: playbackState.durationMs).coerceAtLeast(1L)
    )
    val latestVolume by rememberUpdatedState(volumeLevel)
    val latestBrightness by rememberUpdatedState(brightnessLevel)
    val latestGestureConfig by rememberUpdatedState(gestureConfig)
    val latestOnSeekTo by rememberUpdatedState(onSeekTo)
    val latestOnSeekBy by rememberUpdatedState(onSeekBy)
    val latestOnVolumeChange by rememberUpdatedState(onVolumeChange)
    val latestOnTogglePlayPause by rememberUpdatedState(onTogglePlayPause)
    val latestOnSaveVideoPosition by rememberUpdatedState(onSaveVideoPosition)

    fun refreshTracksFromPlayer(p: Player?) {
        val tracks = p?.currentTracks ?: return
        currentTracksSnapshot = tracks
        audioTrackOptions = extractTrackOptions(tracks, C.TRACK_TYPE_AUDIO)
        textTrackOptions = extractTrackOptions(tracks, C.TRACK_TYPE_TEXT)
    }

    // Clear embedded cue buffer on seeks so delayed captions never get stuck
    LaunchedEffect(progress.positionMs) {
        val prev = lastEmbeddedPosMs
        val now = progress.positionMs
        if (abs(now - prev) > 2_500L && embeddedCueHistory.isNotEmpty()) {
            embeddedCueHistory = emptyList()
        }
        lastEmbeddedPosMs = now
    }

    // Listen to Media3 track, cue & playback parameter updates
    DisposableEffect(player, activeVideoId) {
        if (player != null) {
            refreshTracksFromPlayer(player)
            playbackSpeed = player.playbackParameters.speed
            val listener = object : Player.Listener {
                override fun onTracksChanged(tracks: Tracks) {
                    currentTracksSnapshot = tracks
                    audioTrackOptions = extractTrackOptions(tracks, C.TRACK_TYPE_AUDIO)
                    textTrackOptions = extractTrackOptions(tracks, C.TRACK_TYPE_TEXT)
                }

                override fun onCues(cueGroup: CueGroup) {
                    val text = cueGroup.cues
                        .mapNotNull { it.text?.toString()?.trim()?.takeIf(String::isNotEmpty) }
                        .joinToString("\n")
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    val trimmed = embeddedCueHistory
                        .filter { pos - it.first <= 20_000L }
                        .takeLast(64)
                    embeddedCueHistory = trimmed + (pos to text)
                }

                override fun onPlaybackParametersChanged(playbackParameters: androidx.media3.common.PlaybackParameters) {
                    playbackSpeed = playbackParameters.speed
                }
            }
            player.addListener(listener)
            onDispose {
                player.removeListener(listener)
            }
        } else {
            onDispose {}
        }
    }

    // Load saved external subtitle cues (.srt, .vtt, .ass, .ssa, .ttml/.xml/.dfxp) via one unified engine
    LaunchedEffect(activeVideoId, savedExternalSub) {
        val sub = savedExternalSub
        if (sub == null) {
            externalCues = emptyList()
            externalSubActive = false
            return@LaunchedEffect
        }
        val parsed = SubtitleOffsetHelper.loadCuesFromUri(context, sub.uri, sub.displayName)
        if (parsed.isNotEmpty()) {
            externalCues = parsed
            externalSubActive = true
            subtitleError = null
            // Disable embedded text track so we don't render double subtitles
            player?.let { p ->
                p.trackSelectionParameters = p.trackSelectionParameters
                    .buildUpon()
                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    .build()
            }
        } else {
            externalCues = emptyList()
            externalSubActive = false
            subtitleError = "No se pudo leer el archivo de subtítulos guardado."
        }
    }

    // Show brief resume feedback when reopening a video with saved progress
    LaunchedEffect(activeVideoId, progress.positionMs) {
        if (activeVideoId > 0L &&
            resumeBadgeShownForId != activeVideoId &&
            progress.positionMs >= 3_500L
        ) {
            resumeBadgeShownForId = activeVideoId
            hudInfoText = "Reanudado en ${formatDuration(progress.positionMs)}"
            activeHud = VideoHudType.INFO
            hudClearToken++
        }
    }

    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val displayName = SubtitleOffsetHelper.resolveDisplayName(context, uri)
        val mime = SubtitleOffsetHelper.detectMimeType(displayName)
        if (!SubtitleOffsetHelper.isRealtimeCueSupported(displayName)) {
            subtitleError = "Formato no compatible. Usa archivos .srt, .vtt, .ass, .ssa o .ttml."
            return@rememberLauncherForActivityResult
        }
        val sub = SavedExternalSubtitle(uri = uri, displayName = displayName, mimeType = mime)
        subtitleError = null
        scope.launch {
            val cues = SubtitleOffsetHelper.loadCuesFromUri(context, uri, displayName)
            if (cues.isEmpty()) {
                subtitleError = "No se encontraron líneas válidas en «$displayName»."
            } else {
                if (activeVideoId > 0L) {
                    VideoPlaybackStore.saveExternalSubtitle(context, activeVideoId, sub)
                }
                savedExternalSub = sub
                externalCues = cues
                externalSubActive = true
                embeddedCueHistory = emptyList()
                player?.let { p ->
                    p.trackSelectionParameters = p.trackSelectionParameters
                        .buildUpon()
                        .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                        .build()
                }
                hudInfoText = "Subtítulo: $displayName"
                activeHud = VideoHudType.INFO
                hudClearToken++
            }
        }
    }

    DisposableEffect(Unit) {
        val originalBrightness = activity?.window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        onDispose {
            latestOnSaveVideoPosition()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { win ->
                val lp = win.attributes
                lp.screenBrightness = originalBrightness
                win.attributes = lp
            }
        }
    }

    val handleNavigateBack = {
        latestOnSaveVideoPosition()
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (continueAudioInBackground && playbackState.isPlaying) {
            onMinimizeToAudio()
        } else {
            onPauseAndBack()
        }
    }

    BackHandler(enabled = !isInPipMode) {
        if (activePanel != VideoPanelType.NONE) {
            activePanel = VideoPanelType.NONE
        } else {
            handleNavigateBack()
        }
    }

    LaunchedEffect(isInPipMode) {
        if (isInPipMode) {
            controlsVisible = false
            activePanel = VideoPanelType.NONE
            activeHud = VideoHudType.NONE
            doubleTapSide = 0
        }
    }

    // Auto-hide controls while playing and no panel is open
    LaunchedEffect(controlsVisible, playbackState.isPlaying, activeHud, activePanel, isInPipMode) {
        if (!isInPipMode &&
            controlsVisible &&
            playbackState.isPlaying &&
            activeHud == VideoHudType.NONE &&
            activePanel == VideoPanelType.NONE
        ) {
            delay(3800L)
            controlsVisible = false
        }
    }

    LaunchedEffect(doubleTapCounter) {
        if (doubleTapCounter > 0) {
            delay(650L)
            doubleTapSide = 0
        }
    }

    LaunchedEffect(hudClearToken) {
        if (hudClearToken > 0) {
            delay(1350L)
            activeHud = VideoHudType.NONE
        }
    }

    val applyBrightnessDelta: (Float, Float) -> Unit = { baseBrightness, deltaRatio ->
        val nextBright = (baseBrightness + deltaRatio).coerceIn(0.05f, 1f)
        brightnessLevel = nextBright
        activity?.window?.let { win ->
            val lp = win.attributes
            lp.screenBrightness = nextBright
            win.attributes = lp
        }
    }

    val applyVolumeDelta: (Float, Float) -> Unit = { baseVolume, deltaRatio ->
        val nextVol = (baseVolume + deltaRatio).coerceIn(0f, 1f)
        volumeLevel = nextVol
        latestOnVolumeChange(nextVol)
    }

    val runDoubleTapAction: (VideoGestureAction, Int) -> Unit = { action, side ->
        when (action) {
            VideoGestureAction.NONE -> Unit
            VideoGestureAction.SEEK_BACK_10 -> {
                if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                latestOnSeekBy(-10_000L)
                doubleTapSide = side
                doubleTapLabel = "-10 s"
                doubleTapCounter++
            }
            VideoGestureAction.SEEK_FWD_10 -> {
                if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                latestOnSeekBy(10_000L)
                doubleTapSide = side
                doubleTapLabel = "+10 s"
                doubleTapCounter++
            }
            VideoGestureAction.TOGGLE_PLAY_PAUSE -> {
                haptics.tick()
                latestOnTogglePlayPause()
                hudInfoText = if (playbackState.isPlaying) "Pausa" else "Reproduciendo"
                activeHud = VideoHudType.INFO
                hudClearToken++
            }
            VideoGestureAction.BRIGHTNESS -> {
                val delta = if (side < 0) -0.15f else 0.15f
                applyBrightnessDelta(latestBrightness, delta)
                activeHud = VideoHudType.BRIGHTNESS
                hudClearToken++
            }
            VideoGestureAction.VOLUME -> {
                val delta = if (side < 0) -0.15f else 0.15f
                applyVolumeDelta(latestVolume, delta)
                activeHud = VideoHudType.VOLUME
                hudClearToken++
            }
            VideoGestureAction.SEEK_SCRUB -> Unit
        }
    }

    val targetResizeMode = when (resizeOption) {
        VideoResizeOption.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        VideoResizeOption.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        VideoResizeOption.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    }

    val allowGestureLayer = !isInPipMode && activePanel == VideoPanelType.NONE

    val hasEmbeddedSubSelected = !externalSubActive && textTrackOptions.any { it.isSelected }
    val useDelayedEmbeddedOverlay = hasEmbeddedSubSelected && subtitleOffsetMs > 0L

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (player != null) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        resizeMode = targetResizeMode
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        this.player = player
                    }
                },
                update = { view ->
                    if (view.player != player) {
                        view.player = player
                    }
                    if (view.resizeMode != targetResizeMode) {
                        view.resizeMode = targetResizeMode
                    }
                    val targetSubVisibility = if (externalSubActive || useDelayedEmbeddedOverlay) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                    if (view.subtitleView?.visibility != targetSubVisibility) {
                        view.subtitleView?.visibility = targetSubVisibility
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Single unified subtitle overlay: external (.srt/.vtt/.ass/.ssa/.ttml) OR delayed embedded cues
        if (!isInPipMode) {
            val activeSubText = when {
                externalSubActive && externalCues.isNotEmpty() -> {
                    SubtitleOffsetHelper.findActiveText(
                        cues = externalCues,
                        playbackPositionMs = progress.positionMs,
                        offsetMs = subtitleOffsetMs
                    )
                }
                useDelayedEmbeddedOverlay -> {
                    val delayedTargetMs = progress.positionMs - subtitleOffsetMs
                    embeddedCueHistory
                        .lastOrNull { it.first <= delayedTargetMs }
                        ?.second
                        .orEmpty()
                }
                else -> ""
            }
            if (activeSubText.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            start = 24.dp,
                            end = 24.dp,
                            bottom = if (controlsVisible) 168.dp else 44.dp
                        )
                ) {
                    Text(
                        text = activeSubText,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 23.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Video Gesture Surface (underneath top bar, bottom controls, and modals)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (allowGestureLayer) {
                        Modifier.pointerInput(effects.videoEffectsEnabled, effects.gestureSensitivity) {
                            detectTapGestures(
                                onTap = { controlsVisible = !controlsVisible },
                                onDoubleTap = { offset ->
                                    if (!effects.videoEffectsEnabled) {
                                        latestOnTogglePlayPause()
                                        return@detectTapGestures
                                    }
                                    val cfg = latestGestureConfig
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    when {
                                        offset.x < w * 0.36f -> runDoubleTapAction(cfg.doubleTapLeft, -1)
                                        offset.x > w * 0.64f -> runDoubleTapAction(cfg.doubleTapRight, 1)
                                        else -> runDoubleTapAction(cfg.doubleTapCenter, 0)
                                    }
                                }
                            )
                        }
                    } else Modifier
                )
                .then(
                    if (allowGestureLayer && effects.videoEffectsEnabled) {
                        Modifier.pointerInput(effects.gestureSensitivity) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val touchSlop = viewConfiguration.touchSlop
                                val startX = down.position.x
                                val isLeftHalf = startX < size.width / 2f
                                val sens = 95f / effects.gestureSensitivity.thresholdPx
                                val cfg = latestGestureConfig

                                var accumX = 0f
                                var accumY = 0f
                                var lockedAxis = 0 // 0=undecided, 1=horizontal, 2=vertical
                                var activeDragAction = VideoGestureAction.NONE
                                var prevPos = down.position
                                val basePosMs = latestProgress.positionMs
                                val totalMs = latestDurationMs
                                val baseBrightness = latestBrightness
                                val baseVolume = latestVolume

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        if (lockedAxis != 0 && activeDragAction == VideoGestureAction.SEEK_SCRUB) {
                                            latestOnSeekTo(previewSeekMs)
                                        }
                                        if (lockedAxis != 0 && activeDragAction != VideoGestureAction.NONE) {
                                            hudClearToken++
                                        }
                                        break
                                    }

                                    val delta = change.position - prevPos
                                    prevPos = change.position
                                    accumX += delta.x
                                    accumY += delta.y

                                    if (lockedAxis == 0) {
                                        if (abs(accumX) > touchSlop && abs(accumX) > abs(accumY) * 1.25f) {
                                            if (cfg.horizontalSwipe != VideoGestureAction.NONE) {
                                                lockedAxis = 1
                                                activeDragAction = cfg.horizontalSwipe
                                                when (activeDragAction) {
                                                    VideoGestureAction.SEEK_SCRUB -> {
                                                        previewDurationMs = totalMs
                                                        previewSeekMs = basePosMs
                                                        activeHud = VideoHudType.SEEK
                                                    }
                                                    VideoGestureAction.BRIGHTNESS -> activeHud = VideoHudType.BRIGHTNESS
                                                    VideoGestureAction.VOLUME -> activeHud = VideoHudType.VOLUME
                                                    else -> Unit
                                                }
                                            }
                                        } else if (abs(accumY) > touchSlop && abs(accumY) > abs(accumX) * 1.25f) {
                                            val vertAction = if (isLeftHalf) cfg.leftVertical else cfg.rightVertical
                                            if (vertAction != VideoGestureAction.NONE) {
                                                lockedAxis = 2
                                                activeDragAction = vertAction
                                                when (activeDragAction) {
                                                    VideoGestureAction.SEEK_SCRUB -> {
                                                        previewDurationMs = totalMs
                                                        previewSeekMs = basePosMs
                                                        activeHud = VideoHudType.SEEK
                                                    }
                                                    VideoGestureAction.BRIGHTNESS -> activeHud = VideoHudType.BRIGHTNESS
                                                    VideoGestureAction.VOLUME -> activeHud = VideoHudType.VOLUME
                                                    else -> Unit
                                                }
                                            }
                                        }
                                    }

                                    if (lockedAxis != 0 && activeDragAction != VideoGestureAction.NONE) {
                                        change.consume()
                                        val ratio = if (lockedAxis == 1) {
                                            (accumX / size.width.toFloat().coerceAtLeast(1f)) * sens
                                        } else {
                                            (-accumY / (size.height.toFloat().coerceAtLeast(1f) * 0.65f)) * sens
                                        }
                                        when (activeDragAction) {
                                            VideoGestureAction.SEEK_SCRUB -> {
                                                val maxJumpMs = (totalMs * 0.45f).coerceIn(30_000f, 180_000f)
                                                previewSeekMs = (basePosMs + (ratio * maxJumpMs).toLong()).coerceIn(0L, totalMs)
                                            }
                                            VideoGestureAction.BRIGHTNESS -> applyBrightnessDelta(baseBrightness, ratio)
                                            VideoGestureAction.VOLUME -> applyVolumeDelta(baseVolume, ratio)
                                            else -> Unit
                                        }
                                    }
                                }
                            }
                        }
                    } else Modifier
                )
        )

        // Double-Tap Visual Feedback
        AnimatedVisibility(
            visible = !isInPipMode && doubleTapSide != 0 && doubleTapLabel.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(if (doubleTapSide < 0) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 36.dp)
        ) {
            LiquidGlassCard(cornerRadius = 24.dp, strong = true, tier = LumaGlassTier.MODAL) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (doubleTapSide < 0) Icons.Rounded.Replay10 else Icons.Rounded.Forward10,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = doubleTapLabel,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Brightness / Volume / Seek / Info HUD Pill
        AnimatedVisibility(
            visible = !isInPipMode && activeHud != VideoHudType.NONE,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 74.dp)
        ) {
            LiquidGlassCard(cornerRadius = 20.dp, strong = true, tier = LumaGlassTier.MODAL) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (activeHud) {
                        VideoHudType.BRIGHTNESS -> {
                            Icon(Icons.Rounded.BrightnessHigh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Brillo ${(brightnessLevel * 100).toInt()}%",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        VideoHudType.VOLUME -> {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Volumen ${(volumeLevel * 100).toInt()}%",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        VideoHudType.SEEK -> {
                            Text(
                                text = "${formatDuration(previewSeekMs)} / ${formatDuration(previewDurationMs)}",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        VideoHudType.INFO -> {
                            Text(
                                text = hudInfoText,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        VideoHudType.NONE -> Unit
                    }
                }
            }
        }

        // Controls Overlay
        AnimatedVisibility(
            visible = !isInPipMode && controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.72f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.80f)
                            )
                        )
                    )
            ) {
                // Top Overlay Bar + Compact Scrollable Feature Chips
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(onClick = handleNavigateBack) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver", tint = Color.White)
                            }
                            Text(
                                text = playbackState.currentTitle.ifBlank { "Vídeo" },
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        LiquidGlassCard(
                            cornerRadius = 14.dp,
                            onClick = {
                                haptics.tick()
                                onEnterPip()
                            }
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = "Imagen en imagen",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VideoControlChip(
                            icon = Icons.Rounded.Speed,
                            label = formatSpeedLabel(playbackSpeed),
                            accentColor = palette.accentSecondary,
                            highlighted = abs(playbackSpeed - 1.0f) > 0.01f,
                            onClick = {
                                haptics.tick()
                                activePanel = VideoPanelType.SPEED
                            }
                        )
                        VideoControlChip(
                            icon = Icons.Rounded.Subtitles,
                            label = if (externalSubActive || textTrackOptions.any { it.isSelected }) {
                                if (subtitleOffsetMs != 0L) "Subs (${SubtitleOffsetHelper.formatOffsetLabel(subtitleOffsetMs)})"
                                else "Subtítulos"
                            } else "Subtítulos",
                            accentColor = palette.accentSecondary,
                            highlighted = externalSubActive || textTrackOptions.any { it.isSelected },
                            onClick = {
                                haptics.tick()
                                refreshTracksFromPlayer(player)
                                activePanel = VideoPanelType.SUBTITLES
                            }
                        )
                        if (audioTrackOptions.size > 1) {
                            VideoControlChip(
                                icon = Icons.Rounded.Audiotrack,
                                label = "Audio (${audioTrackOptions.size})",
                                accentColor = palette.accentSecondary,
                                highlighted = true,
                                onClick = {
                                    haptics.tick()
                                    refreshTracksFromPlayer(player)
                                    activePanel = VideoPanelType.AUDIO
                                }
                            )
                        } else if (audioTrackOptions.isNotEmpty()) {
                            VideoControlChip(
                                icon = Icons.Rounded.Audiotrack,
                                label = "Audio",
                                accentColor = palette.accentSecondary,
                                onClick = {
                                    haptics.tick()
                                    refreshTracksFromPlayer(player)
                                    activePanel = VideoPanelType.AUDIO
                                }
                            )
                        }
                        VideoControlChip(
                            icon = Icons.Rounded.TouchApp,
                            label = "Gestos",
                            accentColor = palette.accentSecondary,
                            onClick = {
                                haptics.tick()
                                activePanel = VideoPanelType.GESTURES
                            }
                        )
                        VideoControlChip(
                            icon = Icons.Rounded.AspectRatio,
                            label = resizeOption.label,
                            accentColor = palette.accentSecondary,
                            onClick = {
                                haptics.tick()
                                onCycleResizeOption()
                            }
                        )
                        VideoControlChip(
                            icon = Icons.Rounded.Headphones,
                            label = "Solo audio",
                            accentColor = palette.accentSecondary,
                            onClick = {
                                latestOnSaveVideoPosition()
                                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                onMinimizeToAudio()
                            }
                        )
                        if (onEditInStudio != null) {
                            VideoControlChip(
                                icon = Icons.Rounded.Edit,
                                label = "Editar",
                                accentColor = AureoGoldLight,
                                highlighted = true,
                                onClick = {
                                    haptics.impact()
                                    latestOnSaveVideoPosition()
                                    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                    onEditInStudio()
                                }
                            )
                        }
                        if (onConvertToMp3 != null) {
                            VideoControlChip(
                                icon = Icons.Rounded.AudioFile,
                                label = "MP4 a MP3",
                                accentColor = AureoGoldLight,
                                highlighted = true,
                                onClick = {
                                    haptics.impact()
                                    latestOnSaveVideoPosition()
                                    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                    onConvertToMp3()
                                }
                            )
                        }
                    }
                }

                // Bottom Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    if (showVolumeSlider) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Volumen", color = Color.White, fontSize = 12.sp)
                            Slider(
                                value = playbackState.volume,
                                onValueChange = onVolumeChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = palette.accentSecondary
                                )
                            )
                        }
                    }

                    VideoProgressSection(
                        progressFlow = progressFlow,
                        fallbackDurationMs = playbackState.durationMs,
                        accentSecondary = palette.accentSecondary,
                        onSeekTo = onSeekTo
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showVolumeSlider = !showVolumeSlider }) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Volumen", tint = Color.White)
                        }
                        IconButton(onClick = { onSeekBy(-10_000L) }) {
                            Icon(Icons.Rounded.Replay10, contentDescription = "-10s", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(palette.accentPrimary)
                                .clickable(onClick = onTogglePlayPause),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Reproducir o pausar",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        IconButton(onClick = { onSeekBy(10_000L) }) {
                            Icon(Icons.Rounded.Forward10, contentDescription = "+10s", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        IconButton(onClick = {
                            isLandscape = !isLandscape
                            activity?.requestedOrientation = if (isLandscape) {
                                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                            } else {
                                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                            }
                        }) {
                            Icon(
                                imageVector = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = "Orientación",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

    // Playback Speed Dialog
    if (activePanel == VideoPanelType.SPEED) {
        AlertDialog(
            onDismissRequest = { activePanel = VideoPanelType.NONE },
            title = { Text("Velocidad de reproducción") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VIDEO_SPEED_PRESETS.forEach { preset ->
                        val selected = abs(playbackSpeed - preset) < 0.01f
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) palette.accentSecondary.copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    haptics.tick()
                                    playbackSpeed = preset
                                    onSetPlaybackSpeed(preset)
                                    hudInfoText = "Velocidad ${formatSpeedLabel(preset)}"
                                    activeHud = VideoHudType.INFO
                                    hudClearToken++
                                    activePanel = VideoPanelType.NONE
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (abs(preset - 1.0f) < 0.01f) "1.0x (Normal)" else formatSpeedLabel(preset),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        playbackSpeed = 1.0f
                        onSetPlaybackSpeed(1.0f)
                        activePanel = VideoPanelType.NONE
                    }
                ) {
                    Text("Restablecer 1x")
                }
            },
            dismissButton = {
                TextButton(onClick = { activePanel = VideoPanelType.NONE }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // Audio Tracks Dialog
    if (activePanel == VideoPanelType.AUDIO) {
        AlertDialog(
            onDismissRequest = { activePanel = VideoPanelType.NONE },
            title = { Text("Pistas de audio") },
            text = {
                if (audioTrackOptions.isEmpty()) {
                    Text("Este vídeo utiliza una única pista de audio integrada.")
                } else {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        audioTrackOptions.forEach { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (option.isSelected) palette.accentSecondary.copy(alpha = 0.2f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        val p = player ?: return@clickable
                                        val group = currentTracksSnapshot.groups.getOrNull(option.groupIndex)
                                            ?: return@clickable
                                        haptics.tick()
                                        p.trackSelectionParameters = p.trackSelectionParameters
                                            .buildUpon()
                                            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                                            .addOverride(
                                                TrackSelectionOverride(
                                                    group.mediaTrackGroup,
                                                    listOf(option.trackIndex)
                                                )
                                            )
                                            .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
                                            .build()
                                        refreshTracksFromPlayer(p)
                                        hudInfoText = "Audio: ${option.label}"
                                        activeHud = VideoHudType.INFO
                                        hudClearToken++
                                        activePanel = VideoPanelType.NONE
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.label,
                                        fontWeight = if (option.isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 14.sp
                                    )
                                    if (option.detail.isNotBlank()) {
                                        Text(
                                            text = option.detail,
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                if (option.isSelected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activePanel = VideoPanelType.NONE }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // Subtitles & Sync Offset Dialog
    if (activePanel == VideoPanelType.SUBTITLES) {
        AlertDialog(
            onDismissRequest = { activePanel = VideoPanelType.NONE },
            title = { Text("Subtítulos") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Load External Subtitle File
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, palette.accentSecondary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .clickable {
                                haptics.tick()
                                subtitlePickerLauncher.launch(arrayOf("*/*"))
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cargar subtítulo externo", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Compatible con .srt, .vtt, .ass, .ssa y .ttml", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    subtitleError?.let { err ->
                        Text(err, color = Color(0xFFFF6B6B), fontSize = 12.sp)
                    }

                    // Active external subtitle banner
                    savedExternalSub?.let { ext ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accentSecondary.copy(alpha = 0.12f))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ext.displayName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (externalSubActive) "Subtítulo externo activo (${externalCues.size} líneas)" else "Subtítulo externo guardado",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        savedExternalSub = null
                                        externalCues = emptyList()
                                        externalSubActive = false
                                        subtitleOffsetMs = 0L
                                        if (activeVideoId > 0L) {
                                            VideoPlaybackStore.saveExternalSubtitle(context, activeVideoId, null)
                                            VideoPlaybackStore.saveSubtitleOffsetMs(context, activeVideoId, 0L)
                                        }
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Quitar subtítulo", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // Unified sync controls for external subtitles (-30 s .. +30 s) and embedded tracks (0 .. +15 s)
                    val embeddedSyncActive = !externalSubActive && textTrackOptions.any { it.isSelected }
                    if (externalSubActive || embeddedSyncActive) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accentSecondary.copy(alpha = 0.10f))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val minOffset = if (externalSubActive) -30_000L else 0L
                            val maxOffset = if (externalSubActive) 30_000L else 15_000L
                            val shownOffset = subtitleOffsetMs.coerceIn(minOffset, maxOffset)
                            Text(
                                text = "Sincronización: ${SubtitleOffsetHelper.formatOffsetLabel(shownOffset)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (embeddedSyncActive) {
                                Text(
                                    text = "Integrados: retraso (+) hasta +15 s. Para adelantar (-), usa un archivo externo.",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        val next = (shownOffset - 250L).coerceIn(minOffset, maxOffset)
                                        subtitleOffsetMs = next
                                        if (activeVideoId > 0L) {
                                            VideoPlaybackStore.saveSubtitleOffsetMs(context, activeVideoId, next)
                                        }
                                    },
                                    enabled = shownOffset > minOffset
                                ) { Text("-0.25 s") }
                                TextButton(
                                    onClick = {
                                        subtitleOffsetMs = 0L
                                        if (activeVideoId > 0L) {
                                            VideoPlaybackStore.saveSubtitleOffsetMs(context, activeVideoId, 0L)
                                        }
                                    }
                                ) { Text("0 s") }
                                TextButton(
                                    onClick = {
                                        val next = (shownOffset + 250L).coerceIn(minOffset, maxOffset)
                                        subtitleOffsetMs = next
                                        if (activeVideoId > 0L) {
                                            VideoPlaybackStore.saveSubtitleOffsetMs(context, activeVideoId, next)
                                        }
                                    },
                                    enabled = shownOffset < maxOffset
                                ) { Text("+0.25 s") }
                            }
                        }
                    }

                    // Disable Subtitles Option
                    val anySubSelected = externalSubActive || textTrackOptions.any { it.isSelected }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!anySubSelected) palette.accentSecondary.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable {
                                haptics.tick()
                                externalSubActive = false
                                player?.let { p ->
                                    p.trackSelectionParameters = p.trackSelectionParameters
                                        .buildUpon()
                                        .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                        .build()
                                    refreshTracksFromPlayer(p)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Desactivados", fontSize = 14.sp, fontWeight = if (!anySubSelected) FontWeight.Bold else FontWeight.Normal)
                        if (!anySubSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                        }
                    }

                    if (textTrackOptions.isNotEmpty()) {
                        Text("Pistas integradas", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                        textTrackOptions.forEach { option ->
                            val isSelected = option.isSelected && !externalSubActive
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) palette.accentSecondary.copy(alpha = 0.2f) else Color.Transparent)
                                    .clickable {
                                        val p = player ?: return@clickable
                                        val group = currentTracksSnapshot.groups.getOrNull(option.groupIndex)
                                            ?: return@clickable
                                        haptics.tick()
                                        externalSubActive = false
                                        embeddedCueHistory = emptyList()
                                        if (subtitleOffsetMs < 0L) {
                                            subtitleOffsetMs = 0L
                                        }
                                        p.trackSelectionParameters = p.trackSelectionParameters
                                            .buildUpon()
                                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                            .addOverride(
                                                TrackSelectionOverride(
                                                    group.mediaTrackGroup,
                                                    listOf(option.trackIndex)
                                                )
                                            )
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                            .build()
                                        refreshTracksFromPlayer(p)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(option.label, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                    if (option.detail.isNotBlank()) {
                                        Text(option.detail, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                                if (isSelected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activePanel = VideoPanelType.NONE }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // Configurable Video Gestures Dialog
    if (activePanel == VideoPanelType.GESTURES) {
        val dragOptions = listOf(
            VideoGestureAction.BRIGHTNESS,
            VideoGestureAction.VOLUME,
            VideoGestureAction.SEEK_SCRUB,
            VideoGestureAction.NONE
        )
        val doubleTapOptions = listOf(
            VideoGestureAction.SEEK_BACK_10,
            VideoGestureAction.SEEK_FWD_10,
            VideoGestureAction.TOGGLE_PLAY_PAUSE,
            VideoGestureAction.BRIGHTNESS,
            VideoGestureAction.VOLUME,
            VideoGestureAction.NONE
        )

        val saveGestureUpdate: (VideoGestureConfig) -> Unit = { updated ->
            gestureConfig = updated
            VideoPlaybackStore.saveGestureConfig(context, updated)
        }

        AlertDialog(
            onDismissRequest = { activePanel = VideoPanelType.NONE },
            title = { Text("Gestos del reproductor") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Toca una fila para cambiar la acción del gesto.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    GestureConfigRow(
                        label = "Deslizar vertical izquierdo",
                        current = gestureConfig.leftVertical,
                        onCycle = {
                            val next = cycleGestureAction(gestureConfig.leftVertical, dragOptions)
                            saveGestureUpdate(gestureConfig.copy(leftVertical = next))
                        }
                    )
                    GestureConfigRow(
                        label = "Deslizar vertical derecho",
                        current = gestureConfig.rightVertical,
                        onCycle = {
                            val next = cycleGestureAction(gestureConfig.rightVertical, dragOptions)
                            saveGestureUpdate(gestureConfig.copy(rightVertical = next))
                        }
                    )
                    GestureConfigRow(
                        label = "Deslizar horizontal",
                        current = gestureConfig.horizontalSwipe,
                        onCycle = {
                            val next = cycleGestureAction(gestureConfig.horizontalSwipe, dragOptions)
                            saveGestureUpdate(gestureConfig.copy(horizontalSwipe = next))
                        }
                    )
                    GestureConfigRow(
                        label = "Doble toque izquierdo",
                        current = gestureConfig.doubleTapLeft,
                        onCycle = {
                            val next = cycleGestureAction(gestureConfig.doubleTapLeft, doubleTapOptions)
                            saveGestureUpdate(gestureConfig.copy(doubleTapLeft = next))
                        }
                    )
                    GestureConfigRow(
                        label = "Doble toque central",
                        current = gestureConfig.doubleTapCenter,
                        onCycle = {
                            val next = cycleGestureAction(gestureConfig.doubleTapCenter, doubleTapOptions)
                            saveGestureUpdate(gestureConfig.copy(doubleTapCenter = next))
                        }
                    )
                    GestureConfigRow(
                        label = "Doble toque derecho",
                        current = gestureConfig.doubleTapRight,
                        onCycle = {
                            val next = cycleGestureAction(gestureConfig.doubleTapRight, doubleTapOptions)
                            saveGestureUpdate(gestureConfig.copy(doubleTapRight = next))
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { activePanel = VideoPanelType.NONE }) {
                    Text("Listo")
                }
            },
            dismissButton = {
                TextButton(onClick = { saveGestureUpdate(VideoGestureConfig()) }) {
                    Text("Restablecer")
                }
            }
        )
    }
}

@Composable
private fun VideoControlChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accentColor: Color,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        cornerRadius = 14.dp,
        borderColors = if (highlighted) {
            listOf(accentColor.copy(alpha = 0.85f), accentColor.copy(alpha = 0.45f))
        } else {
            null
        },
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) accentColor else Color.White,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GestureConfigRow(
    label: String,
    current: VideoGestureAction,
    onCycle: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onCycle)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = current.label,
            color = palette.accentSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun cycleGestureAction(
    current: VideoGestureAction,
    options: List<VideoGestureAction>
): VideoGestureAction {
    val idx = options.indexOf(current)
    return if (idx < 0) options.first() else options[(idx + 1) % options.size]
}

private fun extractTrackOptions(tracks: Tracks, trackType: Int): List<TrackOption> {
    val result = mutableListOf<TrackOption>()
    var counter = 1
    tracks.groups.forEachIndexed { groupIdx, group ->
        if (group.type == trackType) {
            for (trackIdx in 0 until group.length) {
                if (!group.isTrackSupported(trackIdx)) continue
                val format = group.getTrackFormat(trackIdx)
                val langCode = format.language?.takeIf { it.isNotBlank() && it != "und" }.orEmpty()
                val langName = if (langCode.isNotEmpty()) {
                    Locale.forLanguageTag(langCode).getDisplayLanguage(Locale.getDefault())
                        .replaceFirstChar { it.titlecase(Locale.getDefault()) }
                        .ifBlank { langCode.uppercase(Locale.ROOT) }
                } else ""
                val title = format.label?.takeIf { it.isNotBlank() }
                    ?: langName.ifBlank {
                        if (trackType == C.TRACK_TYPE_AUDIO) "Pista de audio $counter"
                        else "Subtítulo $counter"
                    }
                val detail = buildString {
                    if (langName.isNotBlank() && title != langName) {
                        append(langName)
                    }
                    if (trackType == C.TRACK_TYPE_AUDIO) {
                        val chLabel = when (format.channelCount) {
                            1 -> "Mono"
                            2 -> "Estéreo"
                            6 -> "5.1"
                            8 -> "7.1"
                            in 3..16 -> "${format.channelCount} canales"
                            else -> ""
                        }
                        if (chLabel.isNotBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append(chLabel)
                        }
                        if (format.bitrate > 0) {
                            if (isNotEmpty()) append(" · ")
                            append("${format.bitrate / 1000} kbps")
                        }
                    } else if (!format.sampleMimeType.isNullOrBlank()) {
                        val mimeShort = format.sampleMimeType!!.substringAfterLast('/').uppercase(Locale.ROOT)
                        if (isNotEmpty()) append(" · ")
                        append(mimeShort)
                    }
                }
                result.add(
                    TrackOption(
                        groupIndex = groupIdx,
                        trackIndex = trackIdx,
                        label = title,
                        language = langCode,
                        detail = detail,
                        isSelected = group.isTrackSelected(trackIdx)
                    )
                )
                counter++
            }
        }
    }
    return result
}

private fun formatSpeedLabel(speed: Float): String {
    return if (abs(speed - speed.toInt()) < 0.01f) {
        "${speed.toInt()}x"
    } else {
        String.format(Locale.US, "%.2f", speed).trimEnd('0').trimEnd('.') + "x"
    }
}

@Composable
private fun VideoProgressSection(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    accentSecondary: Color,
    onSeekTo: (Long) -> Unit
) {
    val progress by progressFlow.collectAsState()
    val displayDuration = progress.durationMs.takeIf { it > 0L } ?: fallbackDurationMs
    val dur = displayDuration.coerceAtLeast(1L)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "${formatDuration(progress.positionMs)} / ${formatDuration(displayDuration)}",
            color = Color.White,
            fontSize = 12.sp
        )
    }

    Slider(
        value = (progress.positionMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f),
        onValueChange = { frac -> onSeekTo((frac * dur).toLong()) },
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = accentSecondary,
            inactiveTrackColor = Color.White.copy(alpha = 0.28f)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
