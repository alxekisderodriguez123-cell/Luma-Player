package com.xanderai.lumaplayer.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode as AnimationRepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.LyricLine
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.RepeatMode
import com.xanderai.lumaplayer.data.model.VisualizerMode
import com.xanderai.lumaplayer.data.repository.MediaShareHelper
import com.xanderai.lumaplayer.playback.AudioVisualizerFrame
import com.xanderai.lumaplayer.ui.components.ArtworkThumbnail
import com.xanderai.lumaplayer.ui.components.AudioVisualizerCanvas
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.lumaRgbGlowBorder
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import com.xanderai.lumaplayer.ui.theme.defaultDynamicPaletteFor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun ExpandedPlayerScreen(
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    visualizerFrameFlow: StateFlow<AudioVisualizerFrame>,
    visualizerMode: VisualizerMode,
    isFavorite: Boolean,
    lyrics: List<LyricLine>,
    ambientColors: Pair<Color, Color>?,
    dynamicPalette: DynamicArtworkPalette? = null,
    lyricsAutoScroll: Boolean = true,
    lyricsKaraoke: Boolean = true,
    lyricsFontScale: Float = 1.0f,
    onToggleLyricsAutoScroll: (Boolean) -> Unit = {},
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onChangeVisualizerMode: (VisualizerMode) -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    canDeleteCurrentTrack: Boolean = false,
    onDeleteCurrentTrack: () -> Unit = {},
    audiobookModeEnabled: Boolean = false,
    audiobookSpeed: Float = 1.0f,
    replayGainEnabled: Boolean = false,
    onSeekBy: ((Long) -> Unit)? = null,
    onOpenTechInfo: (() -> Unit)? = null,
    onOpenAssignTags: (() -> Unit)? = null,
    onBlacklistCurrentTrack: (() -> Unit)? = null,
    onOpenAudiobookBookmarks: (() -> Unit)? = null,
    onOpenShuffleSettings: (() -> Unit)? = null
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val context = LocalContext.current

    var showLyrics by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var coverExpanded by remember { mutableStateOf(false) }
    var swipeOffsetX by remember { mutableFloatStateOf(0f) }
    var swipeOffsetY by remember { mutableFloatStateOf(0f) }
    var swipeDirection by remember { mutableIntStateOf(1) } // 1 = next (R->L), -1 = prev (L->R)

    val fallbackPalette = remember(palette) { defaultDynamicPaletteFor(palette) }
    val activeDynamic = if (effects.effectiveDynamicColors && dynamicPalette != null && dynamicPalette.hasArtwork) {
        dynamicPalette
    } else if (effects.effectiveDynamicColors && ambientColors != null) {
        fallbackPalette.copy(
            primary = ambientColors.first,
            secondary = ambientColors.second,
            accent = ambientColors.second,
            hasArtwork = true
        )
    } else {
        fallbackPalette
    }

    val colorAnimDur = effects.duration(560)
    val dynPrimary by animateColorAsState(activeDynamic.primary, tween(colorAnimDur), label = "dyn_primary")
    val dynSecondary by animateColorAsState(activeDynamic.secondary, tween(colorAnimDur), label = "dyn_secondary")
    val dynAccent by animateColorAsState(activeDynamic.accent, tween(colorAnimDur), label = "dyn_accent")
    val dynComplementary by animateColorAsState(activeDynamic.complementary, tween(colorAnimDur), label = "dyn_comp")
    val dynContrast by animateColorAsState(activeDynamic.contrast, tween(colorAnimDur), label = "dyn_contrast")
    val dynTitleTint by animateColorAsState(
        targetValue = if (effects.effectiveDynamicColors && activeDynamic.hasArtwork) {
            lerp(palette.textPrimary, activeDynamic.accent, if (palette.isDark) 0.24f else 0.16f)
        } else {
            palette.textPrimary
        },
        animationSpec = tween(colorAnimDur),
        label = "dyn_title_tint"
    )
        // Favorite spring pop state
    var favPulse by remember { mutableStateOf(false) }
    LaunchedEffect(favPulse) {
        if (favPulse) {
            delay(220L)
            favPulse = false
        }
    }

    val animatedSwipeX by animateFloatAsState(
        targetValue = swipeOffsetX,
        animationSpec = if (swipeOffsetX == 0f) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else tween(1),
        label = "swipe_drag_follow_x"
    )
    val animatedSwipeY by animateFloatAsState(
        targetValue = swipeOffsetY,
        animationSpec = if (swipeOffsetY == 0f) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        } else tween(1),
        label = "swipe_drag_follow_y"
    )

    val artScale by animateFloatAsState(
        targetValue = when {
            !effects.effectiveArtworkMotion -> 1f
            playbackState.isPlaying -> 1.025f
            else -> 0.955f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "artwork_scale"
    )

    val favScale by animateFloatAsState(
        targetValue = if (favPulse && effects.effectiveAnimations) 1.32f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "fav_heart_scale"
    )

    val shuffleScale by animateFloatAsState(
        targetValue = if (playbackState.shuffleEnabled && effects.effectiveAnimations) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "shuffle_scale"
    )

    val repeatRotation by animateFloatAsState(
        targetValue = when (playbackState.repeatMode) {
            RepeatMode.OFF -> 0f
            RepeatMode.ALL -> 180f
            RepeatMode.ONE -> 360f
        },
        animationSpec = tween(durationMillis = effects.duration(340), easing = FastOutSlowInEasing),
        label = "repeat_rotation"
    )

    val infinitePulse = rememberInfiniteTransition(label = "play_aura_transition")
    val playPulse by infinitePulse.animateFloat(
        initialValue = 1f,
        targetValue = if (playbackState.isPlaying && effects.effectiveAnimations && effects.effectiveLighting) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = AnimationRepeatMode.Reverse
        ),
        label = "play_aura_pulse"
    )

    val playButtonInteraction = remember { MutableInteractionSource() }
    val playButtonPressed by playButtonInteraction.collectIsPressedAsState()
    val playPressScale by animateFloatAsState(
        targetValue = if (playButtonPressed && effects.effectiveAnimations) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "play_btn_press"
    )

    val gestureThreshold = effects.gestureSensitivity.thresholdPx
    val latestOnCollapse by rememberUpdatedState(onCollapse)
    val latestOnNext by rememberUpdatedState(onNext)
    val latestOnPrevious by rememberUpdatedState(onPrevious)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                if (!showLyrics && abs(animatedSwipeY) > 1f) {
                    translationY = animatedSwipeY * 0.25f
                }
            }
    ) {
        // Leaf music-reactive backdrop aura (collects visualizer flow in isolation)
        if (effects.effectiveReactiveBg) {
            ReactivePlayerBackdrop(
                visualizerFrameFlow = visualizerFrameFlow,
                primaryColor = dynPrimary,
                secondaryColor = dynSecondary,
                complementaryColor = dynComplementary,
                isPlaying = playbackState.isPlaying,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar (supports vertical swipe down to collapse / close lyrics, swipe up to open lyrics)
            var headerDragY by remember { mutableFloatStateOf(0f) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(showLyrics, gestureThreshold) {
                        detectVerticalDragGestures(
                            onDragStart = { headerDragY = 0f },
                            onDragEnd = {
                                val th = gestureThreshold * 0.72f
                                if (headerDragY > th) {
                                    if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                                    if (showLyrics) showLyrics = false else latestOnCollapse()
                                } else if (headerDragY < -th && !showLyrics) {
                                    if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                                    showLyrics = true
                                }
                                headerDragY = 0f
                            },
                            onDragCancel = { headerDragY = 0f },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                headerDragY += dragAmount
                            }
                        )
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    haptics.tick()
                    if (showLyrics) showLyrics = false else onCollapse()
                }) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (showLyrics) "Volver al reproductor" else "Minimizar reproductor",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(dynSecondary.copy(alpha = 0.45f))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AnimatedContent(
                        targetState = showLyrics,
                        transitionSpec = {
                            fadeIn(tween(effects.duration(180))) togetherWith fadeOut(tween(effects.duration(140)))
                        },
                        label = "player_header_title"
                    ) { lyricsOpen ->
                        Text(
                            text = if (lyricsOpen) "Letra sincronizada" else "Reproduciendo ahora",
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        haptics.tick()
                        showLyrics = !showLyrics
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = "Mostrar letra",
                            tint = if (showLyrics) dynAccent else palette.textPrimary
                        )
                    }
                    Box {
                        IconButton(onClick = {
                            haptics.tick()
                            showOptionsMenu = true
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Opciones de la canción",
                                tint = palette.textPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showOptionsMenu,
                            onDismissRequest = { showOptionsMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Ver cola de reproducción") },
                                leadingIcon = { Icon(Icons.Rounded.QueueMusic, contentDescription = null) },
                                onClick = {
                                    showOptionsMenu = false
                                    onOpenQueue()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ecualizador y efectos") },
                                leadingIcon = { Icon(Icons.Rounded.Equalizer, contentDescription = null) },
                                onClick = {
                                    showOptionsMenu = false
                                    onOpenEqualizer()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Temporizador de apagado") },
                                leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                                onClick = {
                                    showOptionsMenu = false
                                    showTimerDialog = true
                                }
                            )
                            if (onOpenTechInfo != null) {
                                DropdownMenuItem(
                                    text = { Text("Información técnica de audio") },
                                    leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                                    onClick = {
                                        showOptionsMenu = false
                                        onOpenTechInfo()
                                    }
                                )
                            }
                            if (onOpenAssignTags != null) {
                                DropdownMenuItem(
                                    text = { Text("Etiquetas personalizadas") },
                                    leadingIcon = { Icon(Icons.Rounded.Label, contentDescription = null) },
                                    onClick = {
                                        showOptionsMenu = false
                                        onOpenAssignTags()
                                    }
                                )
                            }
                            if (onOpenAudiobookBookmarks != null) {
                                DropdownMenuItem(
                                    text = { Text("Marcadores / Audiolibro") },
                                    leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                                    onClick = {
                                        showOptionsMenu = false
                                        onOpenAudiobookBookmarks()
                                    }
                                )
                            }
                            if (onOpenShuffleSettings != null) {
                                DropdownMenuItem(
                                    text = { Text("Aleatorio y exclusiones") },
                                    leadingIcon = { Icon(Icons.Rounded.Shuffle, contentDescription = null) },
                                    onClick = {
                                        showOptionsMenu = false
                                        onOpenShuffleSettings()
                                    }
                                )
                            }
                            if (onBlacklistCurrentTrack != null) {
                                DropdownMenuItem(
                                    text = { Text("Excluir de aleatorio") },
                                    leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null) },
                                    onClick = {
                                        showOptionsMenu = false
                                        onBlacklistCurrentTrack()
                                    }
                                )
                            }
                            if (playbackState.currentContentUri != null) {
                                DropdownMenuItem(
                                    text = { Text("Compartir canción") },
                                    leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                                    onClick = {
                                        haptics.tick()
                                        showOptionsMenu = false
                                        MediaShareHelper.shareAudioUri(
                                            context = context,
                                            contentUri = playbackState.currentContentUri,
                                            title = playbackState.currentTitle,
                                            subtitle = playbackState.currentSubtitle
                                        )
                                    }
                                )
                            }
                            if (canDeleteCurrentTrack) {
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Eliminar del dispositivo",
                                            color = palette.danger,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteForever,
                                            contentDescription = null,
                                            tint = palette.danger
                                        )
                                    },
                                    onClick = {
                                        haptics.tick()
                                        showOptionsMenu = false
                                        showDeleteConfirmDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (showLyrics) {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    cornerRadius = 26.dp,
                    strong = true,
                    tier = LumaGlassTier.MODAL
                ) {
                    if (lyrics.isEmpty()) {
                        Box(
                                                        modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(gestureThreshold) {
                                    var dragY = 0f
                                    detectVerticalDragGestures(
                                        onDragStart = { dragY = 0f },
                                        onDragEnd = {
                                            if (dragY > gestureThreshold * 0.8f) {
                                                haptics.tick()
                                                showLyrics = false
                                            }
                                            dragY = 0f
                                        },
                                        onVerticalDrag = { change, amount ->
                                            change.consume()
                                            dragY += amount
                                        }
                                    )
                                }
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontró letra local (.lrc) ni etiqueta incrustada para esta pista.\n\nDesliza hacia abajo para volver.",
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        ExpandedLyricsList(
                            lyrics = lyrics,
                            progressFlow = progressFlow,
                            accentColor = dynAccent,
                            secondaryColor = dynSecondary,
                            autoScrollEnabled = lyricsAutoScroll,
                            karaokeEnabled = lyricsKaraoke,
                            fontScale = lyricsFontScale,
                            onToggleAutoScroll = onToggleLyricsAutoScroll,
                            onRequestCloseLyrics = {
                                if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                                showLyrics = false
                            },
                            onSeekTo = { timeMs ->
                                haptics.tick()
                                onSeekTo(timeMs)
                            }
                        )
                    }
                }
            } else {
                // Protagonist Artwork with unified X (skip track) / Y (collapse or open lyrics) directional gesture
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .pointerInput(playbackState.currentMediaId, gestureThreshold) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val touchSlop = viewConfiguration.touchSlop
                                var accumX = 0f
                                var accumY = 0f
                                var lockedAxis = 0 // 0 = undecided, 1 = horizontal, 2 = vertical
                                var prevPos = down.position

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        if (lockedAxis == 1) {
                                            if (accumX < -gestureThreshold) {
                                                swipeDirection = 1
                                                if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                                                latestOnNext()
                                            } else if (accumX > gestureThreshold) {
                                                swipeDirection = -1
                                                if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                                                latestOnPrevious()
                                            }
                                        } else if (lockedAxis == 2) {
                                            val vThresh = gestureThreshold * 0.9f
                                            if (accumY > vThresh) {
                                                if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                                                latestOnCollapse()
                                            } else if (accumY < -vThresh) {
                                                if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                                                showLyrics = true
                                            }
                                        }
                                        swipeOffsetX = 0f
                                        swipeOffsetY = 0f
                                        break
                                    }

                                    val delta = change.position - prevPos
                                    prevPos = change.position
                                    accumX += delta.x
                                    accumY += delta.y

                                    if (lockedAxis == 0) {
                                        if (abs(accumX) > touchSlop && abs(accumX) > abs(accumY) * 1.15f) {
                                            lockedAxis = 1
                                        } else if (abs(accumY) > touchSlop && abs(accumY) > abs(accumX) * 1.15f) {
                                            lockedAxis = 2
                                        }
                                    }

                                    if (lockedAxis == 1) {
                                        change.consume()
                                        swipeOffsetX = accumX.coerceIn(-360f, 360f)
                                    } else if (lockedAxis == 2) {
                                        change.consume()
                                        swipeOffsetY = accumY.coerceIn(-240f, 240f)
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (effects.effectiveLighting) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        dynPrimary.copy(alpha = if (playbackState.isPlaying) 0.44f else 0.24f),
                                        dynSecondary.copy(alpha = if (playbackState.isPlaying) 0.16f else 0.08f),
                                        Color.Transparent
                                    ),
                                    radius = size.minDimension * 0.56f
                                ),
                                radius = size.minDimension * 0.56f
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = Triple(
                            playbackState.currentMediaId,
                            playbackState.currentArtUri,
                            playbackState.currentTitle
                        ),
                        transitionSpec = {
                            val dur = effects.duration(300)
                            if (!effects.effectiveAnimations) {
                                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                            } else {
                                (slideInHorizontally(tween(dur, easing = FastOutSlowInEasing)) { width ->
                                    if (swipeDirection >= 0) width / 3 else -width / 3
                                } + fadeIn(tween(dur)) + scaleIn(tween(dur), initialScale = 0.93f))
                                    .togetherWith(
                                        slideOutHorizontally(tween(dur, easing = FastOutSlowInEasing)) { width ->
                                            if (swipeDirection >= 0) -width / 3 else width / 3
                                        } + fadeOut(tween((dur - 40).coerceAtLeast(60))) + scaleOut(tween(dur), targetScale = 0.91f)
                                    )
                            }
                        },
                        label = "artwork_directional_transition"
                    ) { (_, artUri, title) ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.84f)
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    translationX = animatedSwipeX
                                    rotationZ = animatedSwipeX * 0.016f
                                    scaleX = artScale
                                    scaleY = artScale
                                    alpha = (1f - abs(animatedSwipeX) / 680f).coerceIn(0.65f, 1f)
                                }
                                .shadow(
                                    elevation = if (effects.effectiveLighting) 30.dp else 10.dp,
                                    shape = RoundedCornerShape(30.dp),
                                    ambientColor = dynPrimary,
                                    spotColor = dynSecondary
                                )
                                .lumaRgbGlowBorder(
                                    enabled = effects.effectiveLighting,
                                    cornerRadius = 30.dp,
                                    borderWidth = 2.2.dp,
                                    glowSpread = 6.dp,
                                    dynamicPalette = activeDynamic,
                                    animate = playbackState.isPlaying,
                                    alphaMultiplier = if (playbackState.isPlaying) 0.96f else 0.45f
                                )
                                .clip(RoundedCornerShape(30.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptics.tick()
                                    coverExpanded = true
                                }
                        ) {
                            ArtworkThumbnail(
                                artUri = artUri,
                                title = title,
                                modifier = Modifier.fillMaxSize(),
                                cornerRadius = 30.dp,
                                targetSizeDp = 320.dp,
                                enableCrossfade = true
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.42f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Ampliar portada",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Real-time Audio Visualizer with dynamic cover palette
                if (effects.effectiveVisualizer) {
                    LiquidGlassCard(
                        cornerRadius = 18.dp,
                        tier = LumaGlassTier.CARD,
                        onClick = {
                            haptics.tick()
                            val modes = VisualizerMode.entries
                            val next = modes[(modes.indexOf(visualizerMode) + 1) % modes.size]
                            onChangeVisualizerMode(next)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            ExpandedAudioVisualizer(
                                visualizerFrameFlow = visualizerFrameFlow,
                                mode = visualizerMode,
                                isPlaying = playbackState.isPlaying,
                                dynamicColors = listOf(dynSecondary, dynPrimary, dynComplementary),
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = visualizerMode.label,
                                color = palette.textMuted,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 2.dp)
                            )
                        }
                    }
                } else {
                    LiquidGlassCard(
                        cornerRadius = 16.dp,
                        tier = LumaGlassTier.ROW,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = palette.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "  Visualizador desactivado (modo ahorro)",
                                color = palette.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Animated Title & Artist with dynamic cover palette tint
            AnimatedContent(
                targetState = Pair(playbackState.currentTitle, playbackState.currentSubtitle),
                transitionSpec = {
                    val dur = effects.duration(260)
                    if (!effects.effectiveAnimations) {
                        fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                    } else {
                        (slideInVertically(tween(dur)) { it / 4 } + fadeIn(tween(dur)))
                            .togetherWith(slideOutVertically(tween(dur)) { -it / 4 } + fadeOut(tween(dur / 2)))
                    }
                },
                label = "track_title_transition"
            ) { (title, subtitle) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title.ifBlank { "Sin pista seleccionada" },
                        color = dynTitleTint,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle.ifBlank { "Aureo Player" },
                        color = if (effects.effectiveDynamicColors && activeDynamic.hasArtwork) dynSecondary else palette.textSecondary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            ExpandedSeekBarSection(
                progressFlow = progressFlow,
                fallbackDurationMs = playbackState.durationMs,
                activeColor = dynSecondary,
                secondaryColor = dynPrimary,
                visualizerFrameFlow = visualizerFrameFlow,
                isPlaying = playbackState.isPlaying,
                trackSeed = playbackState.currentTitle,
                onSeekTo = onSeekTo
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Main Playback Controls with fluid transitions & dynamic colors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        haptics.tick()
                        onToggleShuffle()
                    },
                    modifier = Modifier.graphicsLayer {
                        scaleX = shuffleScale
                        scaleY = shuffleScale
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Reproducción aleatoria",
                        tint = if (playbackState.shuffleEnabled) dynAccent else palette.textMuted
                    )
                }

                IconButton(
                    onClick = {
                        swipeDirection = -1
                        haptics.tick()
                        onPrevious()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Canción anterior",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    if (effects.effectiveLighting) {
                        Box(
                            modifier = Modifier
                                .size(78.dp)
                                .graphicsLayer {
                                    scaleX = playPulse
                                    scaleY = playPulse
                                }
                                .clip(CircleShape)
                                .background(dynPrimary.copy(alpha = if (playbackState.isPlaying) 0.34f else 0.14f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .graphicsLayer {
                                scaleX = playPressScale
                                scaleY = playPressScale
                            }
                            .shadow(18.dp, CircleShape, ambientColor = dynPrimary, spotColor = dynSecondary)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(dynPrimary, dynSecondary))
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            .clickable(
                                interactionSource = playButtonInteraction,
                                indication = null
                            ) {
                                haptics.impact()
                                onTogglePlayPause()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = playbackState.isPlaying,
                            transitionSpec = {
                                (scaleIn(tween(effects.duration(170)), initialScale = 0.72f) + fadeIn(tween(effects.duration(140))))
                                    .togetherWith(scaleOut(tween(effects.duration(120))) + fadeOut(tween(effects.duration(120))))
                            },
                            label = "player_play_pause_icon"
                        ) { playing ->
                            Icon(
                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Reproducir o pausar",
                                tint = dynContrast,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        swipeDirection = 1
                        haptics.tick()
                        onNext()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Siguiente canción",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                IconButton(
                    onClick = {
                        haptics.tick()
                        onCycleRepeat()
                    },
                    modifier = Modifier.graphicsLayer {
                        rotationZ = repeatRotation
                    }
                ) {
                    Icon(
                        imageVector = if (playbackState.repeatMode == RepeatMode.ONE) {
                            Icons.Rounded.RepeatOne
                        } else Icons.Rounded.Repeat,
                        contentDescription = "Repetir",
                        tint = if (playbackState.repeatMode != RepeatMode.OFF) dynAccent else palette.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (audiobookModeEnabled && onSeekBy != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(-30_000L to "-30s", -15_000L to "-15s").forEach { (delta, label) ->
                        Text(
                            text = label,
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.glassSurface)
                                .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    haptics.tick()
                                    onSeekBy(delta)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (onOpenAudiobookBookmarks != null) {
                        Text(
                            text = "${audiobookSpeed}× · Marcadores",
                            color = dynAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(dynPrimary.copy(alpha = 0.16f))
                                .border(1.dp, dynAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .clickable {
                                    haptics.tick()
                                    onOpenAudiobookBookmarks()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    listOf(15_000L to "+15s", 30_000L to "+30s").forEach { (delta, label) ->
                        Text(
                            text = label,
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.glassSurface)
                                .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    haptics.tick()
                                    onSeekBy(delta)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (replayGainEnabled && playbackState.currentReplayGainDb != null) {
                Text(
                    text = "ReplayGain activo: ${String.format(java.util.Locale.US, "%+.1f", playbackState.currentReplayGainDb)} dB",
                    color = dynAccent.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.VolumeDown, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(20.dp))
                Slider(
                    value = playbackState.volume,
                    onValueChange = onVolumeChange,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = dynPrimary,
                        inactiveTrackColor = palette.glassSubtleBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick Actions Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                GlassActionButton(
                    icon = Icons.Rounded.Timer,
                    label = if (playbackState.sleepTimer.active) {
                        "${(playbackState.sleepTimer.remainingSeconds / 60) + 1}m"
                    } else null,
                    active = playbackState.sleepTimer.active,
                    activeTint = dynAccent,
                    onClick = {
                        haptics.tick()
                        showTimerDialog = true
                    }
                )
                GlassActionButton(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    active = isFavorite,
                    activeTint = dynAccent,
                    iconScale = favScale,
                    onClick = {
                        favPulse = true
                        haptics.impact()
                        onToggleFavorite()
                    }
                )
                GlassActionButton(
                    icon = Icons.Rounded.QueueMusic,
                    label = playbackState.queue.takeIf { it.isNotEmpty() }?.size?.toString(),
                    active = false,
                    activeTint = dynAccent,
                    onClick = {
                        haptics.tick()
                        onOpenQueue()
                    }
                )
                GlassActionButton(
                    icon = Icons.Rounded.Equalizer,
                    active = false,
                    activeTint = dynAccent,
                    onClick = {
                        haptics.tick()
                        onOpenEqualizer()
                    }
                )
                if (playbackState.currentContentUri != null) {
                    GlassActionButton(
                        icon = Icons.Rounded.Share,
                        active = false,
                        activeTint = dynAccent,
                        onClick = {
                            haptics.tick()
                            MediaShareHelper.shareAudioUri(
                                context = context,
                                contentUri = playbackState.currentContentUri,
                                title = playbackState.currentTitle,
                                subtitle = playbackState.currentSubtitle
                            )
                        }
                    )
                }
            }
        }
    }

    // Expanded Full-View Artwork Modal
    if (coverExpanded) {
        Dialog(
            onDismissRequest = { coverExpanded = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.88f))
                    .clickable { coverExpanded = false }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ArtworkThumbnail(
                        artUri = playbackState.currentArtUri,
                        title = playbackState.currentTitle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .shadow(28.dp, RoundedCornerShape(32.dp), ambientColor = dynPrimary),
                        cornerRadius = 32.dp,
                        targetSizeDp = 360.dp,
                        enableCrossfade = true
                    )
                    Text(
                        text = playbackState.currentTitle,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = playbackState.currentSubtitle,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    LiquidGlassCard(
                        cornerRadius = 20.dp,
                        tier = LumaGlassTier.MODAL,
                        onClick = { coverExpanded = false }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Cerrar vista", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }

    if (showTimerDialog) {
        SleepTimerDialog(
            active = playbackState.sleepTimer.active,
            remainingSeconds = playbackState.sleepTimer.remainingSeconds,
            onSelectMinutes = { mins ->
                haptics.impact()
                onSetSleepTimer(mins)
                showTimerDialog = false
            },
            onDismiss = { showTimerDialog = false }
        )
    }

    if (showDeleteConfirmDialog) {
        Dialog(onDismissRequest = { showDeleteConfirmDialog = false }) {
            LiquidGlassCard(
                cornerRadius = 26.dp,
                strong = true,
                tier = LumaGlassTier.MODAL,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArtworkThumbnail(
                        artUri = playbackState.currentArtUri,
                        title = playbackState.currentTitle,
                        modifier = Modifier
                            .size(92.dp)
                            .shadow(16.dp, RoundedCornerShape(20.dp)),
                        cornerRadius = 20.dp,
                        targetSizeDp = 96.dp
                    )
                    Text(
                        text = playbackState.currentTitle.ifBlank { "Canción actual" },
                        color = palette.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = playbackState.currentSubtitle.ifBlank { "Artista desconocido" },
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.danger.copy(alpha = 0.14f))
                            .border(1.dp, palette.danger.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "El archivo de audio se eliminará definitivamente del dispositivo. También se quitará de la cola, favoritos, playlists e historial. Esta acción no se puede deshacer.",
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.glassSurfaceStrong)
                                .clickable {
                                    haptics.tick()
                                    showDeleteConfirmDialog = false
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Cancelar",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1.25f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.danger)
                                .clickable {
                                    haptics.impact()
                                    showDeleteConfirmDialog = false
                                    onDeleteCurrentTrack()
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Eliminar definitivamente",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReactivePlayerBackdrop(
    visualizerFrameFlow: StateFlow<AudioVisualizerFrame>,
    primaryColor: Color,
    secondaryColor: Color,
    complementaryColor: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val frame by visualizerFrameFlow.collectAsState()
    val bass = if (isPlaying) frame.bassEnergy else 0.08f
    val mid = if (isPlaying) frame.midEnergy else 0.06f
    val treble = if (isPlaying) frame.trebleEnergy else 0.05f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radiusA = w * (0.48f + bass * 0.28f)
        val centerA = Offset(w * 0.5f, h * 0.34f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryColor.copy(alpha = (0.14f + bass * 0.24f).coerceIn(0.08f, 0.42f)),
                    Color.Transparent
                ),
                center = centerA,
                radius = radiusA
            ),
            center = centerA,
            radius = radiusA
        )

        val radiusB = w * (0.42f + mid * 0.22f)
        val centerB = Offset(w * 0.25f, h * 0.58f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    secondaryColor.copy(alpha = (0.10f + mid * 0.18f).coerceIn(0.05f, 0.30f)),
                    Color.Transparent
                ),
                center = centerB,
                radius = radiusB
            ),
            center = centerB,
            radius = radiusB
        )

        val radiusC = w * (0.36f + treble * 0.18f)
        val centerC = Offset(w * 0.78f, h * 0.24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    complementaryColor.copy(alpha = (0.08f + treble * 0.16f).coerceIn(0.04f, 0.26f)),
                    Color.Transparent
                ),
                center = centerC,
                radius = radiusC
            ),
            center = centerC,
            radius = radiusC
        )

        if (isPlaying && bass > 0.18f) {
            drawCircle(
                color = secondaryColor.copy(alpha = (bass * 0.22f).coerceAtMost(0.24f)),
                radius = w * (0.32f + bass * 0.16f),
                center = centerA,
                style = Stroke(width = 2.5f)
            )
        }
    }
}

@Composable
private fun GlassActionButton(
    icon: ImageVector,
    active: Boolean,
    activeTint: Color,
    label: String? = null,
    iconScale: Float = 1f,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    LiquidGlassCard(
        cornerRadius = 24.dp,
        strong = active,
        tier = LumaGlassTier.CARD,
        onClick = onClick,
        modifier = Modifier.size(50.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) activeTint else palette.textPrimary,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            if (label != null) {
                Text(
                    text = label,
                    color = activeTint,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
fun SleepTimerDialog(
    active: Boolean,
    remainingSeconds: Long,
    onSelectMinutes: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Temporizador de apagado") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (active) {
                    Text("Tiempo restante: ${formatDuration(remainingSeconds * 1000L)}")
                }
                listOf(10, 15, 30, 45, 60).forEach { mins ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectMinutes(mins) }
                            .padding(10.dp)
                    ) {
                        Text("$mins minutos", fontWeight = FontWeight.Medium)
                    }
                }
            }
        },
        confirmButton = {
            if (active) {
                TextButton(onClick = { onSelectMinutes(0) }) {
                    Text("Desactivar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun ExpandedAudioVisualizer(
    visualizerFrameFlow: StateFlow<AudioVisualizerFrame>,
    mode: VisualizerMode,
    isPlaying: Boolean,
    dynamicColors: List<Color>,
    modifier: Modifier = Modifier
) {
    val frame by visualizerFrameFlow.collectAsState()
    AudioVisualizerCanvas(
        frame = frame,
        mode = mode,
        isPlaying = isPlaying,
        dynamicColors = dynamicColors,
        modifier = modifier
    )
}

@Composable
private fun ExpandedSeekBarSection(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    activeColor: Color,
    secondaryColor: Color = Color(0xFF8E6BFF),
    visualizerFrameFlow: StateFlow<AudioVisualizerFrame>? = null,
    isPlaying: Boolean = false,
    trackSeed: String = "",
    onSeekTo: (Long) -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val glassMode = effects.effectiveGlassMode
    val progress by progressFlow.collectAsState()
    val liveFrame = if (visualizerFrameFlow != null && isPlaying && glassMode != LiquidGlassMode.OFF) {
        visualizerFrameFlow.collectAsState().value
    } else null

    var isSeeking by remember { mutableStateOf(false) }
    var seekFraction by remember { mutableFloatStateOf(0f) }

    val totalMs = (progress.durationMs.takeIf { it > 0L } ?: fallbackDurationMs).coerceAtLeast(1L)
    val latestTotalMs by rememberUpdatedState(totalMs)
    val latestOnSeekTo by rememberUpdatedState(onSeekTo)

    val rawProgress = if (isSeeking) seekFraction else {
        (progress.positionMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    }
    val smoothProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = if (isSeeking || !effects.effectiveAnimations) 1 else 180),
        label = "waveform_progress"
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (isSeeking) 1.25f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "seek_thumb_scale"
    )

    val barCount = when (glassMode) {
        LiquidGlassMode.FULL -> 46
        LiquidGlassMode.BALANCED -> 38
        LiquidGlassMode.LIGHT -> 30
        LiquidGlassMode.OFF -> 0
    }
    // Deterministic gentle waveform envelope derived from track metadata so every track has its own curve
    val baseWaveform = remember(trackSeed, barCount) {
        if (barCount <= 0) FloatArray(0)
        else {
            val seed = abs(trackSeed.ifBlank { "Aureo" }.hashCode())
            val f1 = 2.4f + (seed % 5) * 0.45f
            val f2 = 6.2f + ((seed / 7) % 5) * 0.65f
            val p1 = (seed % 31) * 0.2f
            val p2 = ((seed / 13) % 29) * 0.24f
            FloatArray(barCount) { idx ->
                val t = idx.toFloat() / (barCount - 1).coerceAtLeast(1)
                val edge = 0.45f + 0.55f * sin(t * PI).toFloat()
                val w1 = 0.5f + 0.5f * sin(t * PI * f1 + p1).toFloat()
                val w2 = 0.5f + 0.5f * sin(t * PI * f2 + p2).toFloat()
                (0.24f + (w1 * 0.48f + w2 * 0.28f) * edge).coerceIn(0.22f, 0.96f)
            }
        }
    }

    val cyanGlow = lerp(activeColor, Color(0xFF7BE8FF), 0.35f)
    val playedEnd = lerp(secondaryColor, Color(0xFFA07BFF), 0.30f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    haptics.tick()
                    latestOnSeekTo((frac * latestTotalMs).toLong())
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isSeeking = true
                        seekFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        haptics.tick()
                    },
                    onDragEnd = {
                        latestOnSeekTo((seekFraction * latestTotalMs).toLong())
                        isSeeking = false
                    },
                    onDragCancel = {
                        isSeeking = false
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        seekFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val w = size.width
            val h = size.height
            val cy = h / 2f
            val capsuleH = if (barCount > 0) 24.dp.toPx() else 10.dp.toPx()
            val capsuleTop = cy - capsuleH / 2f
            val capsuleR = CornerRadius(capsuleH / 2f, capsuleH / 2f)
            val horizontalPad = 8.dp.toPx()
            val usableW = (w - horizontalPad * 2f).coerceAtLeast(10f)
            val progressX = horizontalPad + usableW * smoothProgress.coerceIn(0f, 1f)

            // 1. Frosted rounded Liquid Glass capsule track backing
            drawRoundRect(
                color = if (palette.isDark) Color.Black.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.34f),
                topLeft = Offset(0f, capsuleTop),
                size = Size(w, capsuleH),
                cornerRadius = capsuleR
            )
            if (glassMode != LiquidGlassMode.OFF) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.44f),
                            Color.Transparent,
                            activeColor.copy(alpha = 0.08f)
                        ),
                        startY = capsuleTop,
                        endY = capsuleTop + capsuleH
                    ),
                    topLeft = Offset(0f, capsuleTop),
                    size = Size(w, capsuleH),
                    cornerRadius = capsuleR
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.42f else 0.72f),
                            palette.glassSubtleBorder.copy(alpha = 0.18f),
                            activeColor.copy(alpha = 0.36f)
                        )
                    ),
                    topLeft = Offset(0f, capsuleTop),
                    size = Size(w, capsuleH),
                    cornerRadius = capsuleR,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // 2. Integrated played glass gradient fill
            val fillW = (progressX - 0f).coerceIn(0f, w)
            if (fillW > 2f) {
                val fillBrush = Brush.horizontalGradient(
                    colors = listOf(
                        cyanGlow.copy(alpha = if (glassMode == LiquidGlassMode.OFF) 0.92f else 0.42f),
                        playedEnd.copy(alpha = if (glassMode == LiquidGlassMode.OFF) 0.92f else 0.36f),
                        cyanGlow.copy(alpha = if (glassMode == LiquidGlassMode.OFF) 0.96f else 0.62f)
                    ),
                    startX = 0f,
                    endX = fillW.coerceAtLeast(12f)
                )
                drawRoundRect(
                    brush = fillBrush,
                    topLeft = Offset(0f, capsuleTop),
                    size = Size(fillW, capsuleH),
                    cornerRadius = capsuleR
                )
            }

            // 3. Integrated audio waveform bars (deterministic track envelope + live spectrum modulation)
            if (barCount > 0) {
                val step = usableW / barCount
                val barW = (step * 0.48f).coerceIn(2f, 4.5f)
                val maxBarH = capsuleH * 0.72f
                val bands = liveFrame?.spectrumBands
                val energyBoost = if (liveFrame != null && glassMode != LiquidGlassMode.LIGHT) {
                    (liveFrame.energy * 0.22f).coerceIn(0f, 0.22f)
                } else 0f

                for (i in 0 until barCount) {
                    val x = horizontalPad + i * step + (step - barW) / 2f
                    val frac = i.toFloat() / (barCount - 1).coerceAtLeast(1)
                    val isPlayed = x + barW * 0.5f <= progressX
                    val distToHead = abs(frac - smoothProgress)

                    var amp = baseWaveform[i]
                    if (bands != null && bands.isNotEmpty() && glassMode != LiquidGlassMode.LIGHT) {
                        val bIdx = ((i * bands.size) / barCount).coerceIn(0, bands.lastIndex)
                        val nearHead = (1f - (distToHead * 4.5f).coerceIn(0f, 1f))
                        amp = (amp * (0.76f + energyBoost) + bands[bIdx] * (0.28f + nearHead * 0.30f))
                            .coerceIn(0.18f, 1.0f)
                    }

                    val bh = (amp * maxBarH).coerceAtLeast(3.5f)
                    val topY = cy - bh / 2f
                    val barColor = if (isPlayed) {
                        lerp(Color.White.copy(alpha = 0.94f), cyanGlow, if (distToHead < 0.08f) 0.1f else 0.38f)
                    } else {
                        Color.White.copy(alpha = if (palette.isDark) 0.28f else 0.56f)
                    }
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, topY),
                        size = Size(barW, bh),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                    )
                }
            }

            // 4. Specular glass thumb with soft luminous halo
            val thumbRadius = 8.5.dp.toPx() * thumbScale
            if (glassMode != LiquidGlassMode.OFF) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            cyanGlow.copy(alpha = if (isSeeking) 0.72f else 0.45f),
                            playedEnd.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(progressX, cy),
                        radius = thumbRadius * 2.2f
                    ),
                    radius = thumbRadius * 2.2f,
                    center = Offset(progressX, cy)
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White,
                        lerp(Color.White, cyanGlow, 0.28f)
                    ),
                    center = Offset(progressX - thumbRadius * 0.25f, cy - thumbRadius * 0.28f),
                    radius = thumbRadius * 1.3f
                ),
                radius = thumbRadius,
                center = Offset(progressX, cy)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.95f),
                radius = thumbRadius,
                center = Offset(progressX, cy),
                style = Stroke(width = 1.25.dp.toPx())
            )
        }
    }

    Spacer(modifier = Modifier.height(2.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val displayMs = if (isSeeking) (seekFraction * totalMs).toLong() else progress.positionMs
        Text(
            text = formatDuration(displayMs),
            color = if (isSeeking) cyanGlow else palette.textSecondary,
            fontSize = 12.sp,
            fontWeight = if (isSeeking) FontWeight.Bold else FontWeight.Medium
        )
        Text(
            text = formatDuration(totalMs.takeIf { fallbackDurationMs > 0L || progress.durationMs > 0L } ?: 0L),
            color = palette.textMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ExpandedLyricsList(
    lyrics: List<LyricLine>,
    progressFlow: StateFlow<PlaybackProgress>,
    accentColor: Color,
    secondaryColor: Color,
    autoScrollEnabled: Boolean,
    karaokeEnabled: Boolean,
    fontScale: Float,
    onToggleAutoScroll: (Boolean) -> Unit,
    onRequestCloseLyrics: () -> Unit,
    onSeekTo: (Long) -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val progress by progressFlow.collectAsState()

    val isSynchronized = remember(lyrics) { lyrics.any { it.isSynchronized && it.timeMs >= 0L } }
    val activeIdx = if (isSynchronized) {
        lyrics.indexOfLast { it.isSynchronized && it.timeMs in 0L..progress.positionMs }
    } else -1

    var userPausedScroll by remember(lyrics) { mutableStateOf(false) }

    // Detect manual scrolling so we pause auto-follow cleanly without fighting the user
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress && isSynchronized && autoScrollEnabled) {
            userPausedScroll = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val viewportHalfPx = remember(maxHeight, density) {
            with(density) { (maxHeight / 3f).roundToPx() }
        }

        LaunchedEffect(activeIdx, isSynchronized, autoScrollEnabled, userPausedScroll) {
            if (isSynchronized && autoScrollEnabled && !userPausedScroll && activeIdx in lyrics.indices) {
                if (effects.effectiveAnimations) {
                    listState.animateScrollToItem(index = activeIdx, scrollOffset = -viewportHalfPx)
                } else {
                    listState.scrollToItem(index = activeIdx, scrollOffset = -viewportHalfPx)
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Lyrics status & auto-scroll control bar (also swipe-down handle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        var dragY = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dragY = 0f },
                            onDragEnd = {
                                if (dragY > 80f) onRequestCloseLyrics()
                                dragY = 0f
                            },
                            onVerticalDrag = { change, amount ->
                                change.consume()
                                dragY += amount
                            }
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isSynchronized) "Toca un verso para saltar" else "Letra sin marcas de tiempo",
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
                if (isSynchronized) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (autoScrollEnabled && !userPausedScroll) {
                                    secondaryColor.copy(alpha = 0.22f)
                                } else palette.glassSurface
                            )
                            .clickable {
                                userPausedScroll = false
                                onToggleAutoScroll(!autoScrollEnabled || userPausedScroll)
                                if (activeIdx in lyrics.indices) {
                                    scope.launch {
                                        listState.animateScrollToItem(activeIdx, -viewportHalfPx)
                                    }
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "Auto-scroll",
                            tint = if (autoScrollEnabled && !userPausedScroll) secondaryColor else palette.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = when {
                                userPausedScroll -> "Reanudar sync"
                                autoScrollEnabled -> "Auto-scroll"
                                else -> "Manual"
                            },
                            color = if (autoScrollEnabled && !userPausedScroll) secondaryColor else palette.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            val scaleFactor = fontScale.coerceIn(0.8f, 1.45f)

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                itemsIndexed(
                    items = lyrics,
                    key = { idx, line -> "${idx}_${line.timeMs}" },
                    contentType = { _, _ -> "lyric_line" }
                ) { idx, line ->
                    val isCurrent = isSynchronized && idx == activeIdx
                    val isPast = isSynchronized && activeIdx >= 0 && idx < activeIdx
                    val lineAlpha by animateFloatAsState(
                        targetValue = when {
                            !isSynchronized -> 0.9f
                            isCurrent -> 1f
                            isPast -> 0.44f
                            else -> 0.72f
                        },
                        animationSpec = tween(durationMillis = effects.duration(280)),
                        label = "lyric_alpha_$idx"
                    )
                    val lineScale by animateFloatAsState(
                        targetValue = if (isCurrent && effects.effectiveAnimations) 1.03f else 1f,
                        animationSpec = tween(durationMillis = effects.duration(260)),
                        label = "lyric_scale_$idx"
                    )

                    val renderedText = if (isCurrent && karaokeEnabled && line.words.isNotEmpty()) {
                        val pos = progress.positionMs
                        buildAnnotatedString {
                            line.words.forEachIndexed { wIdx, word ->
                                val reached = pos >= word.startMs
                                val activeWord = pos in word.startMs..word.endMs
                                withStyle(
                                    SpanStyle(
                                        color = when {
                                            activeWord -> Color.White
                                            reached -> accentColor
                                            else -> accentColor.copy(alpha = 0.48f)
                                        },
                                        fontWeight = if (reached) FontWeight.ExtraBold else FontWeight.SemiBold
                                    )
                                ) {
                                    append(word.text)  
                                          }
                                if (wIdx < line.words.lastIndex) append(" ")
                            }
                        }
                    } else {
                        null
                    }

                    val lineColor by animateColorAsState(
                        targetValue = when {
                            !isSynchronized -> palette.textPrimary
                            isCurrent -> accentColor
                            isPast -> palette.textMuted
                            else -> palette.textSecondary
                        },
                        animationSpec = tween(durationMillis = effects.duration(260)),
                        label = "lyric_color_$idx"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = lineAlpha
                                scaleX = lineScale
                                scaleY = lineScale
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .then(
                                if (isCurrent) {
                                    Modifier.background(secondaryColor.copy(alpha = 0.14f))
                                } else Modifier
                            )
                            .then(
                                if (line.isSynchronized && line.timeMs >= 0L) {
                                    Modifier.clickable { onSeekTo(line.timeMs) }
                                } else Modifier
                            )
                            .padding(horizontal = 10.dp, vertical = if (isCurrent) 8.dp else 4.dp)
                    ) {
                        if (renderedText != null) {
                            Text(
                                text = renderedText,
                                fontSize = (20f * scaleFactor).sp,
                                lineHeight = (27f * scaleFactor).sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = line.text,
                                color = lineColor,
                                fontSize = (if (isCurrent) 20f else 16f).times(scaleFactor).sp,
                                lineHeight = (if (isCurrent) 27f else 22f).times(scaleFactor).sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}                          
