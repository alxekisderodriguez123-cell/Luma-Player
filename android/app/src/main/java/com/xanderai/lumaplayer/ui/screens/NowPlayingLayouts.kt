package com.xanderai.lumaplayer.ui.screens

import android.net.Uri
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Scale
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.NowPlayingStyle
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.RepeatMode
import com.xanderai.lumaplayer.ui.components.ArtworkThumbnail
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LiquidGlassProfiles
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.lumaRgbGlowBorder
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaBackdropLayer
import com.xanderai.lumaplayer.ui.theme.LocalLumaContentLayer
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive

internal val AureoGoldLight = Color(0xFFF5D38A)
internal val AureoGoldRich = Color(0xFFD99838)
internal val AureoGoldSoftText = Color(0xFFE0C285)
// Mapped to crisp Aureo sky-cyan (replaces muted green while keeping symbol compatibility)
internal val AureoMint = Color(0xFF4EC2F6)
internal val AureoCyan = Color(0xFF38A8E8)

internal data class NowPlayingRenderCallbacks(
    val onTogglePlayPause: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onSeekTo: (Long) -> Unit,
    val onVolumeChange: (Float) -> Unit,
    val onToggleShuffle: () -> Unit,
    val onCycleRepeat: () -> Unit,
    val onToggleFavorite: () -> Unit,
    val onOpenQueue: () -> Unit,
    val onOpenEqualizer: () -> Unit,
    val onOpenTimer: () -> Unit,
    val onShare: () -> Unit,
    val onSeekBy: ((Long) -> Unit)? = null,
    val onOpenBookmarks: (() -> Unit)? = null,
    val onExpandArtwork: () -> Unit = {},
    val onSwipeCollapse: () -> Unit = {},
    val onSwipeLyrics: () -> Unit = {},
    val onSwipeDirectionChange: (Int) -> Unit = {}
)

@Composable
internal fun NowPlayingStyleStage(
    style: NowPlayingStyle,
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    activeDynamic: DynamicArtworkPalette,
    dynPrimary: Color,
    dynSecondary: Color,
    dynAccent: Color,
    dynContrast: Color,
    dynTitleTint: Color,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    swipeDirection: Int,
    callbacks: NowPlayingRenderCallbacks,
    topBarContent: @Composable (immersiveOverlay: Boolean) -> Unit,
    foregroundModifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()

    val goldPrimary = remember(dynPrimary, effects.effectiveDynamicColors) {
        if (effects.effectiveDynamicColors) lerp(AureoGoldLight, dynPrimary, 0.22f) else AureoGoldLight
    }
    val goldSecondary = remember(dynSecondary, effects.effectiveDynamicColors) {
        if (effects.effectiveDynamicColors) lerp(AureoGoldRich, dynSecondary, 0.22f) else AureoGoldRich
    }
    val subtitleColor = remember(
        palette.isDark,
        palette.textSecondary,
        effects.effectiveDynamicColors,
        activeDynamic.hasArtwork,
        dynSecondary
    ) {
        val baseSub = if (palette.isDark) AureoGoldSoftText else lerp(palette.textSecondary, AureoGoldRich, 0.42f)
        if (effects.effectiveDynamicColors && activeDynamic.hasArtwork) {
            lerp(baseSub, dynSecondary, 0.30f)
        } else {
            baseSub
        }
    }

    var swipeOffsetX by remember { mutableFloatStateOf(0f) }
    var swipeOffsetY by remember { mutableFloatStateOf(0f) }

    val animatedSwipeX by animateFloatAsState(
        targetValue = swipeOffsetX,
        animationSpec = if (swipeOffsetX == 0f) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else tween(1),
        label = "np_swipe_x"
    )
    val animatedSwipeY by animateFloatAsState(
        targetValue = swipeOffsetY,
        animationSpec = if (swipeOffsetY == 0f) {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        } else tween(1),
        label = "np_swipe_y"
    )

    val gestureThreshold = effects.gestureSensitivity.thresholdPx
    val latestCallbacks by rememberUpdatedState(callbacks)

    val gestureModifier = Modifier.pointerInput(playbackState.currentMediaId, gestureThreshold) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val touchSlop = viewConfiguration.touchSlop
            var accumX = 0f
            var accumY = 0f
            var lockedAxis = 0
            var prevPos = down.position

            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                    if (lockedAxis == 1) {
                        if (accumX < -gestureThreshold) {
                            latestCallbacks.onSwipeDirectionChange(1)
                            if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                            latestCallbacks.onNext()
                        } else if (accumX > gestureThreshold) {
                            latestCallbacks.onSwipeDirectionChange(-1)
                            if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                            latestCallbacks.onPrevious()
                        }
                    } else if (lockedAxis == 2) {
                        val vThresh = gestureThreshold * 0.9f
                        if (accumY > vThresh) {
                            if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                            latestCallbacks.onSwipeCollapse()
                        } else if (accumY < -vThresh) {
                            if (effects.effectiveGestureHaptics) haptics.impact() else haptics.tick()
                            latestCallbacks.onSwipeLyrics()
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
                    swipeOffsetX = accumX.coerceIn(-340f, 340f)
                } else if (lockedAxis == 2) {
                    change.consume()
                    swipeOffsetY = accumY.coerceIn(-220f, 220f)
                }
            }
        }
    }

    val playerBackdropLayer = rememberGraphicsLayer()
    val recordPlayerBackdrop = style == NowPlayingStyle.FLOATING_GLASS_CARD &&
        effects.effectiveGlassMode != LiquidGlassMode.OFF &&
        effects.effectiveGlassMode != LiquidGlassMode.LIGHT &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (recordPlayerBackdrop) {
                        Modifier.drawWithContent {
                            playerBackdropLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(playerBackdropLayer)
                        }
                    } else Modifier
                )
        ) {
            NowPlayingCoverBackdrop(
                artUri = playbackState.currentArtUri,
                title = playbackState.currentTitle,
                primaryColor = dynPrimary,
                secondaryColor = dynSecondary,
                hasArtwork = activeDynamic.hasArtwork,
                isImmersiveStyle = style == NowPlayingStyle.IMMERSIVE_FULL_COVER
            )
        }

        CompositionLocalProvider(
            LocalLumaBackdropLayer provides if (recordPlayerBackdrop) playerBackdropLayer else LocalLumaBackdropLayer.current,
            LocalLumaContentLayer provides if (recordPlayerBackdrop) playerBackdropLayer else LocalLumaContentLayer.current
        ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(foregroundModifier)
                .graphicsLayer {
                    if (abs(animatedSwipeY) > 1f) {
                        translationY = animatedSwipeY * 0.24f
                    }
                }
        ) {
            when (style) {
            NowPlayingStyle.CLASSIC_AUREO -> {
                ClassicAureoLayout(
                    playbackState = playbackState,
                    progressFlow = progressFlow,
                    isFavorite = isFavorite,
                    activeDynamic = activeDynamic,
                    dynPrimary = dynPrimary,
                    dynSecondary = dynSecondary,
                    dynAccent = dynAccent,
                    dynContrast = dynContrast,
                    dynTitleTint = dynTitleTint,
                    goldPrimary = goldPrimary,
                    goldSecondary = goldSecondary,
                    subtitleColor = subtitleColor,
                    audiobookSpeed = audiobookSpeed,
                    replayGainEnabled = replayGainEnabled,
                    swipeDirection = swipeDirection,
                    animatedSwipeX = animatedSwipeX,
                    gestureModifier = gestureModifier,
                    callbacks = callbacks,
                    haptics = haptics,
                    topBarContent = { topBarContent(false) }
                )
            }

            NowPlayingStyle.VINYL_NEEDLE -> {
                VinylNeedleLayout(
                    playbackState = playbackState,
                    progressFlow = progressFlow,
                    isFavorite = isFavorite,
                    dynAccent = dynAccent,
                    dynTitleTint = dynTitleTint,
                    goldPrimary = goldPrimary,
                    goldSecondary = goldSecondary,
                    subtitleColor = subtitleColor,
                    audiobookSpeed = audiobookSpeed,
                    replayGainEnabled = replayGainEnabled,
                    animatedSwipeX = animatedSwipeX,
                    gestureModifier = gestureModifier,
                    callbacks = callbacks,
                    haptics = haptics,
                    topBarContent = { topBarContent(false) }
                )
            }

            NowPlayingStyle.IMMERSIVE_FULL_COVER -> {
                ImmersiveFullCoverLayout(
                    playbackState = playbackState,
                    progressFlow = progressFlow,
                    isFavorite = isFavorite,
                    dynAccent = dynAccent,
                    goldPrimary = goldPrimary,
                    goldSecondary = goldSecondary,
                    subtitleColor = if (effects.effectiveDynamicColors && activeDynamic.hasArtwork) {
                        lerp(AureoGoldSoftText, dynSecondary, 0.30f)
                    } else AureoGoldSoftText,
                    audiobookSpeed = audiobookSpeed,
                    replayGainEnabled = replayGainEnabled,
                    animatedSwipeX = animatedSwipeX,
                    gestureModifier = gestureModifier,
                    callbacks = callbacks,
                    haptics = haptics,
                    topBarContent = { topBarContent(true) }
                )
            }

            NowPlayingStyle.WAVE_SPECTRUM_AUREO -> {
                WaveSpectrumAureoLayout(
                    playbackState = playbackState,
                    progressFlow = progressFlow,
                    isFavorite = isFavorite,
                    dynAccent = dynAccent,
                    dynTitleTint = dynTitleTint,
                    goldPrimary = goldPrimary,
                    goldSecondary = goldSecondary,
                    subtitleColor = subtitleColor,
                    audiobookSpeed = audiobookSpeed,
                    replayGainEnabled = replayGainEnabled,
                    swipeDirection = swipeDirection,
                    animatedSwipeX = animatedSwipeX,
                    gestureModifier = gestureModifier,
                    callbacks = callbacks,
                    haptics = haptics,
                    topBarContent = { topBarContent(false) }
                )
            }

            NowPlayingStyle.FLOATING_GLASS_CARD -> {
                FloatingGlassCardLayout(
                    playbackState = playbackState,
                    progressFlow = progressFlow,
                    isFavorite = isFavorite,
                    dynAccent = dynAccent,
                    dynTitleTint = dynTitleTint,
                    goldPrimary = goldPrimary,
                    goldSecondary = goldSecondary,
                    subtitleColor = subtitleColor,
                    audiobookSpeed = audiobookSpeed,
                    replayGainEnabled = replayGainEnabled,
                    swipeDirection = swipeDirection,
                    animatedSwipeX = animatedSwipeX,
                    gestureModifier = gestureModifier,
                    callbacks = callbacks,
                    haptics = haptics,
                    topBarContent = { topBarContent(false) }
                )
            }

            NowPlayingStyle.CIRCULAR_AUREO_RING -> {
                CircularAureoRingLayout(
                    playbackState = playbackState,
                    progressFlow = progressFlow,
                    isFavorite = isFavorite,
                    dynAccent = dynAccent,
                    dynTitleTint = dynTitleTint,
                    goldPrimary = goldPrimary,
                    goldSecondary = goldSecondary,
                    subtitleColor = subtitleColor,
                    audiobookSpeed = audiobookSpeed,
                    replayGainEnabled = replayGainEnabled,
                    animatedSwipeX = animatedSwipeX,
                    gestureModifier = gestureModifier,
                    callbacks = callbacks,
                    haptics = haptics,
                    topBarContent = { topBarContent(false) }
                )
            }
        }
        }
        }
    }
}

/**
 * Dynamic cover-art blurred backdrop shared across all 6 Now Playing styles and Lyrics mode.
 * Uses bounded Coil decoding + RenderEffect blur on API 31+ with graceful radial-scrim fallback
 * on older Android builds, battery-saver mode, or tracks without artwork.
 */
@Composable
internal fun NowPlayingCoverBackdrop(
    artUri: Uri?,
    title: String,
    primaryColor: Color,
    secondaryColor: Color,
    hasArtwork: Boolean,
    isImmersiveStyle: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val context = LocalContext.current
    val useDarkScrim = palette.isDark || isImmersiveStyle

    val baseDeep = remember(useDarkScrim, palette.backgroundMid) {
        if (useDarkScrim) Color(0xFF070B10) else lerp(palette.backgroundMid, Color(0xFFEEF2F7), 0.5f)
    }
    var artLoadFailed by remember(artUri) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseDeep)
    ) {
        Crossfade(
            targetState = artUri,
            animationSpec = tween(durationMillis = if (effects.effectiveAnimations) 520 else 1),
            label = "np_cover_backdrop_crossfade"
        ) { targetUri ->
            var loadFailed by remember(targetUri) { mutableStateOf(false) }
            val request = remember(context, targetUri, effects.effectiveAnimations) {
                targetUri?.let {
                    ImageRequest.Builder(context)
                        .data(it)
                        .size(360)
                        .scale(Scale.FILL)
                        .allowRgb565(false)
                        .crossfade(effects.effectiveAnimations)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build()
                }
            }

            if (request != null && !loadFailed) {
                val blurRadius = when {
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.S -> 0.dp
                    effects.batterySaverMode -> 5.dp
                    effects.effectiveBlurLevel <= 0f -> 5.dp
                    else -> 9.dp
                }
                AsyncImage(
                    model = request,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    onError = {
                        loadFailed = true
                        if (targetUri == artUri) {
                            artLoadFailed = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.06f
                            scaleY = 1.06f
                            alpha = when {
                                isImmersiveStyle -> 0.78f
                                useDarkScrim -> 0.80f
                                else -> 0.68f
                            }
                        }
                        .then(
                            if (blurRadius > 0.dp) {
                                Modifier.blur(blurRadius, BlurredEdgeTreatment.Rectangle)
                            } else {
                                Modifier
                            }
                        )
                )
            }
        }

        // Preserve original cover colors; apply radial palette glow only as fallback when artwork is absent or fails
        if (artUri == null || artLoadFailed) {
            val tintStrength = if (useDarkScrim) 0.42f else 0.24f
            Canvas(modifier = Modifier.fillMaxSize()) {
                val topGlow = Offset(size.width * 0.22f, size.height * 0.20f)
                val bottomGlow = Offset(size.width * 0.84f, size.height * 0.72f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = tintStrength), Color.Transparent),
                        center = topGlow,
                        radius = size.maxDimension * 0.65f
                    ),
                    center = topGlow,
                    radius = size.maxDimension * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondaryColor.copy(alpha = tintStrength * 0.88f), Color.Transparent),
                        center = bottomGlow,
                        radius = size.maxDimension * 0.68f
                    ),
                    center = bottomGlow,
                    radius = size.maxDimension * 0.68f
                )
            }
        }

        // Zone-aware translucent scrim: darker behind header and bottom controls, open through the cover area
        val scrimBrush = if (useDarkScrim) {
            Brush.verticalGradient(
                0.00f to Color(0xFF06090E).copy(alpha = if (isImmersiveStyle) 0.34f else 0.48f),
                0.18f to Color(0xFF06090E).copy(alpha = if (isImmersiveStyle) 0.14f else 0.18f),
                0.48f to Color(0xFF070B11).copy(alpha = 0.22f),
                0.70f to Color(0xFF070B11).copy(alpha = 0.56f),
                0.86f to Color(0xFF070B10).copy(alpha = 0.72f),
                1.00f to Color(0xFF070B10).copy(alpha = 0.80f)
            )
        } else {
            Brush.verticalGradient(
                0.00f to baseDeep.copy(alpha = 0.58f),
                0.18f to baseDeep.copy(alpha = 0.26f),
                0.48f to baseDeep.copy(alpha = 0.30f),
                0.70f to baseDeep.copy(alpha = 0.62f),
                0.86f to baseDeep.copy(alpha = 0.76f),
                1.00f to baseDeep.copy(alpha = 0.84f)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimBrush)
        )
    }
}

@Composable
private fun ClassicAureoLayout(
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    activeDynamic: DynamicArtworkPalette,
    dynPrimary: Color,
    dynSecondary: Color,
    dynAccent: Color,
    dynContrast: Color,
    dynTitleTint: Color,
    goldPrimary: Color,
    goldSecondary: Color,
    subtitleColor: Color,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    swipeDirection: Int,
    animatedSwipeX: Float,
    gestureModifier: Modifier,
    callbacks: NowPlayingRenderCallbacks,
    haptics: LumaHapticsController,
    topBarContent: @Composable () -> Unit
) {
    val effects = LocalLumaEffects.current
    val artScale by animateFloatAsState(
        targetValue = when {
            !effects.effectiveArtworkMotion -> 1f
            playbackState.isPlaying -> 1.02f
            else -> 0.96f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "classic_art_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        topBarContent()

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(gestureModifier),
            contentAlignment = Alignment.Center
        ) {
            if (effects.effectiveLighting) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                dynPrimary.copy(alpha = if (playbackState.isPlaying) 0.42f else 0.22f),
                                goldPrimary.copy(alpha = if (playbackState.isPlaying) 0.14f else 0.06f),
                                Color.Transparent
                            ),
                            radius = size.minDimension * 0.56f
                        ),
                        radius = size.minDimension * 0.56f
                    )
                }
            }

            AnimatedContent(
                targetState = Triple(playbackState.currentMediaId, playbackState.currentArtUri, playbackState.currentTitle),
                transitionSpec = artworkTransitionSpec(effects.effectiveAnimations, effects.duration(300), swipeDirection),
                label = "classic_artwork_transition"
            ) { (_, artUri, title) ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            translationX = animatedSwipeX
                            rotationZ = animatedSwipeX * 0.015f
                            scaleX = artScale
                            scaleY = artScale
                            alpha = (1f - abs(animatedSwipeX) / 680f).coerceIn(0.65f, 1f)
                        }
                        .shadow(
                            elevation = if (effects.effectiveLighting) 24.dp else 10.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = Color.Black,
                            spotColor = dynPrimary.copy(alpha = 0.45f)
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable {
                            haptics.tick()
                            callbacks.onExpandArtwork()
                        }
                ) {
                    ArtworkThumbnail(
                        artUri = artUri,
                        title = title,
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 24.dp,
                        targetSizeDp = 340.dp,
                        enableCrossfade = true
                    )
                    ExpandCoverCornerButton(modifier = Modifier.align(Alignment.BottomEnd))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        NowPlayingTitleArtistBlock(
            title = playbackState.currentTitle,
            subtitle = playbackState.currentSubtitle,
            titleColor = dynTitleTint,
            subtitleColor = subtitleColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        NowPlayingHorizontalSeekBar(
            progressFlow = progressFlow,
            fallbackDurationMs = playbackState.durationMs,
            activeStartColor = AureoCyan,
            activeEndColor = goldPrimary,
            onSeekTo = callbacks.onSeekTo
        )

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingTransportRow(
            playbackState = playbackState,
            goldStart = goldPrimary,
            goldEnd = goldSecondary,
            activeAccent = dynAccent,
            buttonContrast = dynContrast,
            haptics = haptics,
            onToggleShuffle = callbacks.onToggleShuffle,
            onPrevious = callbacks.onPrevious,
            onTogglePlayPause = callbacks.onTogglePlayPause,
            onNext = callbacks.onNext,
            onCycleRepeat = callbacks.onCycleRepeat,
            onSwipeDirectionChange = callbacks.onSwipeDirectionChange
        )

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingQuickJumpSpeedRow(
            audiobookSpeed = audiobookSpeed,
            accentColor = AureoMint,
            onSeekBy = callbacks.onSeekBy,
            onOpenBookmarks = callbacks.onOpenBookmarks,
            haptics = haptics
        )

        ReplayGainTag(replayGainEnabled, playbackState.currentReplayGainDb, dynAccent)

        Spacer(modifier = Modifier.height(10.dp))

        NowPlayingQuickActionsRow(
            playbackState = playbackState,
            isFavorite = isFavorite,
            activeAccent = AureoMint,
            circleContainer = false,
            callbacks = callbacks,
            haptics = haptics
        )
    }
}

@Composable
private fun VinylNeedleLayout(
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    dynAccent: Color,
    dynTitleTint: Color,
    goldPrimary: Color,
    goldSecondary: Color,
    subtitleColor: Color,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    animatedSwipeX: Float,
    gestureModifier: Modifier,
    callbacks: NowPlayingRenderCallbacks,
    haptics: LumaHapticsController,
    topBarContent: @Composable () -> Unit
) {
    val effects = LocalLumaEffects.current
    val palette = LocalLumaPalette.current
    val progress by progressFlow.collectAsState()
    val totalMs = (progress.durationMs.takeIf { it > 0L } ?: playbackState.durationMs).coerceAtLeast(1L)

    var vinylAngleDeg by remember { mutableFloatStateOf(0f) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubTargetMs by remember(playbackState.currentMediaId) { mutableStateOf(0L) }

    val latestTotalMs by rememberUpdatedState(totalMs)
    val latestCurrentPosMs by rememberUpdatedState(progress.positionMs.coerceIn(0L, totalMs))
    val latestCallbacks by rememberUpdatedState(callbacks)

    // Continuous vinyl spin retaining its exact angle when paused or manually scrubbed
    LaunchedEffect(playbackState.isPlaying, effects.effectiveArtworkMotion, isScrubbing) {
        if (playbackState.isPlaying && effects.effectiveArtworkMotion && !isScrubbing) {
            var lastNanos = 0L
            while (isActive) {
                withFrameNanos { now ->
                    if (lastNanos != 0L) {
                        val dtSec = ((now - lastNanos).coerceIn(0L, 50_000_000L)) / 1_000_000_000f
                        vinylAngleDeg = (vinylAngleDeg + dtSec * 28f) % 360f
                    }
                    lastNanos = now
                }
            }
        }
    }

    val needleEngagement by animateFloatAsState(
        targetValue = when {
            isScrubbing -> 0.55f
            playbackState.isPlaying -> 1f
            else -> 0f
        },
        animationSpec = tween(
            durationMillis = effects.duration(if (isScrubbing) 140 else 440),
            easing = FastOutSlowInEasing
        ),
        label = "vinyl_tonearm_engagement"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        topBarContent()

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(gestureModifier),
            contentAlignment = Alignment.Center
        ) {
            val discSize = minOf(maxWidth * 0.87f, maxHeight * 0.92f).coerceIn(205.dp, 326.dp)
            val turntableContainerSize = discSize + 40.dp

            Box(
                modifier = Modifier
                    .size(turntableContainerSize)
                    .graphicsLayer {
                        translationX = animatedSwipeX * 0.72f
                        alpha = (1f - abs(animatedSwipeX) / 720f).coerceIn(0.7f, 1f)
                    },
                contentAlignment = Alignment.Center
            ) {
                // Dual Golden + Cyan ambient platter halo
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension * 0.495f
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                goldPrimary.copy(alpha = if (playbackState.isPlaying || isScrubbing) 0.52f else 0.28f),
                                Color.Transparent,
                                AureoCyan.copy(alpha = if (playbackState.isPlaying || isScrubbing) 0.46f else 0.22f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        ),
                        radius = r
                    )
                }

                // Tactile Interactive Vinyl Disc (rotate to scrub forward/backward smoothly)
                Box(
                    modifier = Modifier
                        .size(discSize)
                        .shadow(
                            elevation = 24.dp,
                            shape = CircleShape,
                            ambientColor = Color.Black,
                            spotColor = goldPrimary.copy(alpha = 0.45f)
                        )
                        .clip(CircleShape)
                        .pointerInput(playbackState.currentMediaId) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val outerR = minOf(size.width, size.height) / 2f
                                val dx0 = down.position.x - cx
                                val dy0 = down.position.y - cy
                                val dist0 = sqrt(dx0 * dx0 + dy0 * dy0)
                                // Accept gestures across platter body (outer groove & label)
                                if (dist0 > outerR * 1.06f) return@awaitEachGesture

                                val slop = viewConfiguration.touchSlop * 0.75f
                                var movedDist = 0f
                                var startedScrub = false
                                var lastAngleDeg = Math.toDegrees(atan2(dy0.toDouble(), dx0.toDouble())).toFloat()
                                var scrubFloatMs = latestCurrentPosMs.toFloat()
                                var hapticAccumDeg = 0f

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        if (startedScrub) {
                                            latestCallbacks.onSeekTo(scrubFloatMs.toLong().coerceIn(0L, latestTotalMs))
                                            isScrubbing = false
                                        } else if (movedDist < slop) {
                                            haptics.tick()
                                            latestCallbacks.onExpandArtwork()
                                        }
                                        break
                                    }

                                    val stepX = change.position.x - change.previousPosition.x
                                    val stepY = change.position.y - change.previousPosition.y
                                    movedDist += sqrt(stepX * stepX + stepY * stepY)

                                    val dx = change.position.x - cx
                                    val dy = change.position.y - cy
                                    val distNow = sqrt(dx * dx + dy * dy)

                                    if (!startedScrub && movedDist > slop && distNow >= outerR * 0.14f) {
                                        startedScrub = true
                                        isScrubbing = true
                                        scrubFloatMs = latestCurrentPosMs.toFloat()
                                        scrubTargetMs = scrubFloatMs.toLong()
                                        lastAngleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                        haptics.tick()
                                    }

                                    if (startedScrub) {
                                        change.consume()
                                        if (distNow >= outerR * 0.12f) {
                                            val currentAngleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                            var deltaDeg = currentAngleDeg - lastAngleDeg
                                            // Wrap seamlessly across +180° / -180° boundary
                                            if (deltaDeg > 180f) deltaDeg -= 360f
                                            if (deltaDeg < -180f) deltaDeg += 360f
                                            lastAngleDeg = currentAngleDeg

                                            vinylAngleDeg = (vinylAngleDeg + deltaDeg + 360f) % 360f

                                            // 1 full 360° turntable revolution scrubs ~1/6 of the song (14s..45s bounds)
                                            val msPerTurn = (latestTotalMs.toFloat() / 6f).coerceIn(14_000f, 45_000f)
                                            scrubFloatMs = (scrubFloatMs + (deltaDeg / 360f) * msPerTurn)
                                                .coerceIn(0f, latestTotalMs.toFloat())
                                            scrubTargetMs = scrubFloatMs.toLong()

                                            hapticAccumDeg += abs(deltaDeg)
                                            if (hapticAccumDeg >= 32f) {
                                                hapticAccumDeg = 0f
                                                haptics.tick()
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerR = size.minDimension / 2f

                        // Multi-layered deep vinyl platter body + outer bevel
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF20252E),
                                    Color(0xFF0A0D11),
                                    Color(0xFF151922),
                                    Color(0xFF090B0F)
                                ),
                                center = center,
                                radius = outerR
                            ),
                            radius = outerR,
                            center = center
                        )

                        // Rotating micro-grooves & tonal track bands
                        rotate(degrees = vinylAngleDeg, pivot = center) {
                            val labelOuterR = outerR * 0.53f
                            var ringR = labelOuterR + 3.dp.toPx()
                            var idx = 0
                            while (ringR < outerR - 3.5.dp.toPx()) {
                                val bandGap = idx % 14 == 0
                                val alpha = when {
                                    bandGap -> 0.20f
                                    idx % 3 == 0 -> 0.13f
                                    else -> 0.055f
                                }
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = ringR,
                                    center = center,
                                    style = Stroke(width = if (bandGap) 1.15.dp.toPx() else 0.72.dp.toPx())
                                )
                                ringR += if (bandGap) 4.2.dp.toPx() else 2.9.dp.toPx()
                                idx++
                            }

                            // Subtle radial notch marks on groove edge so tactile spin rotation is clearly perceptible
                            val markerR1 = outerR * 0.90f
                            val markerR2 = outerR * 0.955f
                            for (m in 0 until 4) {
                                val rad = Math.toRadians(m * 90.0)
                                drawLine(
                                    color = goldPrimary.copy(alpha = 0.28f),
                                    start = Offset(
                                        center.x + (markerR1 * cos(rad)).toFloat(),
                                        center.y + (markerR1 * sin(rad)).toFloat()
                                    ),
                                    end = Offset(
                                        center.x + (markerR2 * cos(rad)).toFloat(),
                                        center.y + (markerR2 * sin(rad)).toFloat()
                                    ),
                                    strokeWidth = 1.4.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Fixed anisotropic turntable lamp reflections (conic light wedges)
                        drawCircle(
                            brush = Brush.sweepGradient(
                                0.00f to Color.Transparent,
                                0.09f to Color.White.copy(alpha = 0.14f),
                                0.16f to Color.Transparent,
                                0.50f to Color.Transparent,
                                0.59f to Color.White.copy(alpha = 0.12f),
                                0.67f to Color.Transparent,
                                1.00f to Color.Transparent,
                                center = center
                            ),
                            radius = outerR * 0.97f,
                            center = center
                        )

                        // Outer raised metallic bevel + warm gold-cyan rim
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    AureoCyan.copy(alpha = 0.78f),
                                    goldPrimary.copy(alpha = 0.88f),
                                    goldSecondary.copy(alpha = 0.64f),
                                    AureoCyan.copy(alpha = 0.78f)
                                ),
                                center = center
                            ),
                            radius = outerR - 1.4.dp.toPx(),
                            center = center,
                            style = Stroke(width = 2.4.dp.toPx())
                        )

                        // Crisp inner glass rim shadow
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.45f),
                            radius = outerR * 0.54f,
                            center = center,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    // Rotating center album label + machined metallic spindle
                    Box(
                        modifier = Modifier
                            .size(discSize * 0.52f)
                            .graphicsLayer { rotationZ = vinylAngleDeg }
                            .clip(CircleShape)
                            .border(2.2.dp, goldPrimary.copy(alpha = 0.84f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        ArtworkThumbnail(
                            artUri = playbackState.currentArtUri,
                            title = playbackState.currentTitle,
                            modifier = Modifier.fillMaxSize(),
                            cornerRadius = discSize,
                            targetSizeDp = 260.dp,
                            enableCrossfade = true
                        )
                        // Subtle inner label ring & metallic spindle assembly
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF15181E).copy(alpha = 0.90f))
                                .border(1.4.dp, goldPrimary.copy(alpha = 0.85f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFFF6F7F9), Color(0xFF8C94A0))
                                        )
                                    )
                            )
                        }
                    }
                }

                // Stylized Counterweighted Metallic Tonearm & Golden Cartridge at top-right
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pivot = Offset(size.width * 0.885f, size.height * 0.145f)
                    // 0° parked outward, +21° engaged neatly on outer/mid vinyl groove
                    val armRotationDeg = -21f + needleEngagement * 21f

                    rotate(degrees = armRotationDeg, pivot = pivot) {
                        val counterEnd = Offset(pivot.x + size.minDimension * 0.045f, pivot.y - size.minDimension * 0.095f)
                        val elbow = Offset(pivot.x - size.minDimension * 0.025f, pivot.y + size.minDimension * 0.255f)
                        val tip = Offset(elbow.x - size.minDimension * 0.115f, elbow.y + size.minDimension * 0.165f)

                        // Machined rear counterweight cylinder
                        drawLine(
                            color = Color(0xFF67707C),
                            start = pivot,
                            end = counterEnd,
                            strokeWidth = 5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            brush = Brush.linearGradient(
                                listOf(Color(0xFFE6E9EE), Color(0xFF6E7682), goldSecondary)
                            ),
                            radius = 9.dp.toPx(),
                            center = counterEnd
                        )
                        drawCircle(
                            color = goldPrimary.copy(alpha = 0.7f),
                            radius = 9.dp.toPx(),
                            center = counterEnd,
                            style = Stroke(width = 1.1.dp.toPx())
                        )

                        // S-curve arm drop shadow on platter
                        val shadowPath = Path().apply {
                            moveTo(pivot.x + 3.dp.toPx(), pivot.y + 4.dp.toPx())
                            quadraticTo(
                                elbow.x + 11.dp.toPx(),
                                elbow.y - 2.dp.toPx(),
                                tip.x + 4.dp.toPx(),
                                tip.y + 6.dp.toPx()
                            )
                        }
                        drawPath(
                            path = shadowPath,
                            color = Color.Black.copy(alpha = 0.42f),
                            style = Stroke(width = 7.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Main brushed titanium-silver & gold tonearm tube
                        val armPath = Path().apply {
                            moveTo(pivot.x, pivot.y)
                            quadraticTo(elbow.x + 8.dp.toPx(), elbow.y - 6.dp.toPx(), tip.x, tip.y)
                        }
                        drawPath(
                            path = armPath,
                            brush = Brush.linearGradient(
                                listOf(Color(0xFFF0F2F5), Color(0xFFB3BCC7), goldPrimary),
                                start = pivot,
                                end = tip
                            ),
                            style = Stroke(width = 4.8.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Headshell cartridge + finger lift + diamond stylus point
                        rotate(degrees = 33f, pivot = tip) {
                            // Subtle side finger lift
                            drawLine(
                                color = goldPrimary,
                                start = Offset(tip.x + 6.dp.toPx(), tip.y + 4.dp.toPx()),
                                end = Offset(tip.x + 13.dp.toPx(), tip.y + 2.dp.toPx()),
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawRoundRect(
                                brush = Brush.linearGradient(listOf(goldPrimary, goldSecondary, Color(0xFF8E5C1E))),
                                topLeft = Offset(tip.x - 7.5.dp.toPx(), tip.y - 5.dp.toPx()),
                                size = Size(15.dp.toPx(), 21.dp.toPx()),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.42f),
                                topLeft = Offset(tip.x - 7.5.dp.toPx(), tip.y - 5.dp.toPx()),
                                size = Size(15.dp.toPx(), 21.dp.toPx()),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                style = Stroke(width = 0.9.dp.toPx())
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.95f),
                                radius = 2.2.dp.toPx(),
                                center = Offset(tip.x, tip.y + 13.5.dp.toPx())
                            )
                        }
                    }

                    // Tonearm gimbal pivot base assembly
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.50f),
                        radius = 22.dp.toPx(),
                        center = pivot
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF333944), Color(0xFF1A1E26), Color(0xFF0E1116)),
                            center = pivot,
                            radius = 20.dp.toPx()
                        ),
                        radius = 19.5.dp.toPx(),
                        center = pivot
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(goldPrimary, goldSecondary, Color(0xFF473720)),
                            center = pivot,
                            radius = 14.dp.toPx()
                        ),
                        radius = 13.dp.toPx(),
                        center = pivot
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.55f),
                        radius = 19.5.dp.toPx(),
                        center = pivot,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    drawCircle(
                        color = goldPrimary,
                        radius = 5.5.dp.toPx(),
                        center = pivot
                    )
                }

                // Live tactile scrub timestamp pill floating cleanly while rotating the vinyl
                if (isScrubbing) {
                    Text(
                        text = "${formatDuration(scrubTargetMs)} / ${formatDuration(totalMs)}",
                        color = Color(0xFF0C0F14),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.linearGradient(listOf(goldPrimary, goldSecondary)))
                            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingTitleArtistBlock(
            title = playbackState.currentTitle,
            subtitle = playbackState.currentSubtitle,
            titleColor = dynTitleTint,
            subtitleColor = subtitleColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        NowPlayingHorizontalSeekBar(
            progressFlow = progressFlow,
            fallbackDurationMs = playbackState.durationMs,
            activeStartColor = AureoCyan,
            activeEndColor = goldPrimary,
            onSeekTo = callbacks.onSeekTo
        )

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingTransportRow(
            playbackState = playbackState,
            goldStart = goldPrimary,
            goldEnd = goldSecondary,
            activeAccent = dynAccent,
            buttonContrast = Color(0xFF0A0D12),
            haptics = haptics,
            onToggleShuffle = callbacks.onToggleShuffle,
            onPrevious = callbacks.onPrevious,
            onTogglePlayPause = callbacks.onTogglePlayPause,
            onNext = callbacks.onNext,
            onCycleRepeat = callbacks.onCycleRepeat,
            onSwipeDirectionChange = callbacks.onSwipeDirectionChange
        )

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingQuickJumpSpeedRow(
            audiobookSpeed = audiobookSpeed,
            accentColor = AureoMint,
            onSeekBy = callbacks.onSeekBy,
            onOpenBookmarks = callbacks.onOpenBookmarks,
            haptics = haptics
        )

        ReplayGainTag(replayGainEnabled, playbackState.currentReplayGainDb, dynAccent)

        Spacer(modifier = Modifier.height(10.dp))

        NowPlayingQuickActionsRow(
            playbackState = playbackState,
            isFavorite = isFavorite,
            activeAccent = AureoMint,
            circleContainer = false,
            callbacks = callbacks,
            haptics = haptics
        )
    }
}

@Composable
private fun ImmersiveFullCoverLayout(
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    dynAccent: Color,
    goldPrimary: Color,
    goldSecondary: Color,
    subtitleColor: Color,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    animatedSwipeX: Float,
    gestureModifier: Modifier,
    callbacks: NowPlayingRenderCallbacks,
    haptics: LumaHapticsController,
    topBarContent: @Composable () -> Unit
) {
    val darkSurfaceBottom = Color(0xFF0B1117)

    Box(modifier = Modifier.fillMaxSize()) {
        // Upper full-bleed cover fading smoothly downward
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.60f)
                .then(gestureModifier)
                .clickable {
                    haptics.tick()
                    callbacks.onExpandArtwork()
                }
        ) {
            ArtworkThumbnail(
                artUri = playbackState.currentArtUri,
                title = playbackState.currentTitle,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = animatedSwipeX * 0.45f
                        alpha = (1f - abs(animatedSwipeX) / 860f).coerceIn(0.7f, 1f)
                    },
                cornerRadius = 0.dp,
                targetSizeDp = 420.dp,
                enableCrossfade = true
            )

            // Top contrast scrim under header controls
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.72f),
                                Color.Black.copy(alpha = 0.30f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Bottom seamless dark fade melting into controls zone
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.56f)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                darkSurfaceBottom.copy(alpha = 0.58f),
                                darkSurfaceBottom.copy(alpha = 0.94f),
                                darkSurfaceBottom
                            )
                        )
                    )
            )
        }

        // Lower dark gradient backing extending cleanly to bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.46f)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            darkSurfaceBottom.copy(alpha = 0.95f),
                            Color(0xFF0A0F14)
                        )
                    )
                )
        )

        // Header overlaid cleanly at top
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            topBarContent()
        }

        // Controls anchored cleanly at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            NowPlayingTitleArtistBlock(
                title = playbackState.currentTitle,
                subtitle = playbackState.currentSubtitle,
                titleColor = Color.White,
                subtitleColor = subtitleColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            NowPlayingHorizontalSeekBar(
                progressFlow = progressFlow,
                fallbackDurationMs = playbackState.durationMs,
                activeStartColor = Color(0xFF7B907D),
                activeEndColor = goldPrimary,
                forceDarkSurface = true,
                onSeekTo = callbacks.onSeekTo
            )

            Spacer(modifier = Modifier.height(6.dp))

            NowPlayingTransportRow(
                playbackState = playbackState,
                goldStart = goldPrimary,
                goldEnd = goldSecondary,
                activeAccent = dynAccent,
                buttonContrast = Color.White,
                forceDarkSurface = true,
                haptics = haptics,
                onToggleShuffle = callbacks.onToggleShuffle,
                onPrevious = callbacks.onPrevious,
                onTogglePlayPause = callbacks.onTogglePlayPause,
                onNext = callbacks.onNext,
                onCycleRepeat = callbacks.onCycleRepeat,
                onSwipeDirectionChange = callbacks.onSwipeDirectionChange
            )

            Spacer(modifier = Modifier.height(6.dp))

            NowPlayingQuickJumpSpeedRow(
                audiobookSpeed = audiobookSpeed,
                accentColor = AureoMint,
                forceDarkSurface = true,
                onSeekBy = callbacks.onSeekBy,
                onOpenBookmarks = callbacks.onOpenBookmarks,
                haptics = haptics
            )

            ReplayGainTag(replayGainEnabled, playbackState.currentReplayGainDb, dynAccent)

            Spacer(modifier = Modifier.height(10.dp))

            NowPlayingQuickActionsRow(
                playbackState = playbackState,
                isFavorite = isFavorite,
                activeAccent = AureoMint,
                circleContainer = false,
                forceDarkSurface = true,
                callbacks = callbacks,
                haptics = haptics
            )
        }
    }
}

@Composable
private fun WaveSpectrumAureoLayout(
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    dynAccent: Color,
    dynTitleTint: Color,
    goldPrimary: Color,
    goldSecondary: Color,
    subtitleColor: Color,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    swipeDirection: Int,
    animatedSwipeX: Float,
    gestureModifier: Modifier,
    callbacks: NowPlayingRenderCallbacks,
    haptics: LumaHapticsController,
    topBarContent: @Composable () -> Unit
) {
    val effects = LocalLumaEffects.current
    val waveSamples = remember(playbackState.currentMediaId, playbackState.currentTitle, playbackState.durationMs) {
        buildDeterministicWaveSamples(
            mediaId = playbackState.currentMediaId,
            title = playbackState.currentTitle,
            durationMs = playbackState.durationMs,
            count = 64
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        topBarContent()

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(gestureModifier),
            contentAlignment = Alignment.Center
        ) {
            val coverSize = minOf(maxWidth * 0.62f, maxHeight * 0.86f).coerceIn(148.dp, 240.dp)
            AnimatedContent(
                targetState = Triple(playbackState.currentMediaId, playbackState.currentArtUri, playbackState.currentTitle),
                transitionSpec = artworkTransitionSpec(effects.effectiveAnimations, effects.duration(280), swipeDirection),
                label = "wave_artwork_transition"
            ) { (_, artUri, title) ->
                Box(
                    modifier = Modifier
                        .size(coverSize)
                        .graphicsLayer {
                            translationX = animatedSwipeX * 0.72f
                            rotationZ = animatedSwipeX * 0.012f
                            alpha = (1f - abs(animatedSwipeX) / 700f).coerceIn(0.68f, 1f)
                        }
                        .shadow(22.dp, RoundedCornerShape(22.dp), ambientColor = goldPrimary, spotColor = AureoCyan)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.4.dp, goldPrimary.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                        .clickable {
                            haptics.tick()
                            callbacks.onExpandArtwork()
                        }
                ) {
                    ArtworkThumbnail(
                        artUri = artUri,
                        title = title,
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 22.dp,
                        targetSizeDp = 240.dp,
                        enableCrossfade = true
                    )
                    ExpandCoverCornerButton(modifier = Modifier.align(Alignment.BottomEnd))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingTitleArtistBlock(
            title = playbackState.currentTitle,
            subtitle = playbackState.currentSubtitle,
            titleColor = dynTitleTint,
            subtitleColor = subtitleColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive static waveform scrubber (deterministic non-FFT visual)
        WaveformScrubberBar(
            waveSamples = waveSamples,
            progressFlow = progressFlow,
            fallbackDurationMs = playbackState.durationMs,
            playedStartColor = goldSecondary,
            playedEndColor = goldPrimary,
            unplayedColor = AureoCyan,
            onSeekTo = callbacks.onSeekTo
        )

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingTransportRow(
            playbackState = playbackState,
            goldStart = goldPrimary,
            goldEnd = goldSecondary,
            activeAccent = dynAccent,
            buttonContrast = Color.White,
            haptics = haptics,
            onToggleShuffle = callbacks.onToggleShuffle,
            onPrevious = callbacks.onPrevious,
            onTogglePlayPause = callbacks.onTogglePlayPause,
            onNext = callbacks.onNext,
            onCycleRepeat = callbacks.onCycleRepeat,
            onSwipeDirectionChange = callbacks.onSwipeDirectionChange
        )

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingQuickJumpSpeedRow(
            audiobookSpeed = audiobookSpeed,
            accentColor = AureoMint,
            onSeekBy = callbacks.onSeekBy,
            onOpenBookmarks = callbacks.onOpenBookmarks,
            haptics = haptics
        )

        ReplayGainTag(replayGainEnabled, playbackState.currentReplayGainDb, dynAccent)

        Spacer(modifier = Modifier.height(10.dp))

        NowPlayingQuickActionsRow(
            playbackState = playbackState,
            isFavorite = isFavorite,
            activeAccent = AureoMint,
            circleContainer = false,
            callbacks = callbacks,
            haptics = haptics
        )
    }
}

@Composable
private fun FloatingGlassCardLayout(
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    dynAccent: Color,
    dynTitleTint: Color,
    goldPrimary: Color,
    goldSecondary: Color,
    subtitleColor: Color,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    swipeDirection: Int,
    animatedSwipeX: Float,
    gestureModifier: Modifier,
    callbacks: NowPlayingRenderCallbacks,
    haptics: LumaHapticsController,
    topBarContent: @Composable () -> Unit
) {
    val effects = LocalLumaEffects.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        topBarContent()

        Spacer(modifier = Modifier.height(6.dp))

        // Main Floating Liquid Glass Panel refracting the live dynamic album-art backdrop behind it
        LiquidGlassCard(
            cornerRadius = 28.dp,
            strong = false,
            tier = LumaGlassTier.MODAL,
            opticalProfile = LiquidGlassProfiles.OPTICAL.copy(
                refractionStrength = 0.90f,
                blurScale = 0.72f,
                surfaceOpacity = 0.50f,
                reflectionIntensity = 0.88f,
                lightingIntensity = 0.90f
            ),
            useContentBackdrop = false,
            ambientTintColor = goldPrimary,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .then(gestureModifier),
                    contentAlignment = Alignment.Center
                ) {
                    val artSize = minOf(maxWidth, maxHeight).coerceAtLeast(130.dp)
                    AnimatedContent(
                        targetState = Triple(playbackState.currentMediaId, playbackState.currentArtUri, playbackState.currentTitle),
                        transitionSpec = artworkTransitionSpec(effects.effectiveAnimations, effects.duration(280), swipeDirection),
                        label = "floating_card_art"
                    ) { (_, artUri, title) ->
                        Box(
                            modifier = Modifier
                                .size(artSize)
                                .graphicsLayer {
                                    translationX = animatedSwipeX * 0.7f
                                    rotationZ = animatedSwipeX * 0.014f
                                    alpha = (1f - abs(animatedSwipeX) / 700f).coerceIn(0.68f, 1f)
                                }
                                .clip(RoundedCornerShape(22.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(22.dp))
                                .clickable {
                                    haptics.tick()
                                    callbacks.onExpandArtwork()
                                }
                        ) {
                            ArtworkThumbnail(
                                artUri = artUri,
                                title = title,
                                modifier = Modifier.fillMaxSize(),
                                cornerRadius = 22.dp,
                                targetSizeDp = 280.dp,
                                enableCrossfade = true
                            )
                            ExpandCoverCornerButton(modifier = Modifier.align(Alignment.BottomEnd))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                NowPlayingTitleArtistBlock(
                    title = playbackState.currentTitle,
                    subtitle = playbackState.currentSubtitle,
                    titleColor = dynTitleTint,
                    subtitleColor = subtitleColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                NowPlayingHorizontalSeekBar(
                    progressFlow = progressFlow,
                    fallbackDurationMs = playbackState.durationMs,
                    activeStartColor = AureoCyan,
                    activeEndColor = goldPrimary,
                    onSeekTo = callbacks.onSeekTo
                )

                Spacer(modifier = Modifier.height(4.dp))

                NowPlayingTransportRow(
                    playbackState = playbackState,
                    goldStart = goldPrimary,
                    goldEnd = goldSecondary,
                    activeAccent = dynAccent,
                    buttonContrast = Color.White,
                    playSize = 62.dp,
                    haptics = haptics,
                    onToggleShuffle = callbacks.onToggleShuffle,
                    onPrevious = callbacks.onPrevious,
                    onTogglePlayPause = callbacks.onTogglePlayPause,
                    onNext = callbacks.onNext,
                    onCycleRepeat = callbacks.onCycleRepeat,
                    onSwipeDirectionChange = callbacks.onSwipeDirectionChange
                )

                Spacer(modifier = Modifier.height(4.dp))

                NowPlayingQuickJumpSpeedRow(
                    audiobookSpeed = audiobookSpeed,
                    accentColor = AureoMint,
                    onSeekBy = callbacks.onSeekBy,
                    onOpenBookmarks = callbacks.onOpenBookmarks,
                    haptics = haptics
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        ReplayGainTag(replayGainEnabled, playbackState.currentReplayGainDb, dynAccent)

        Spacer(modifier = Modifier.height(10.dp))

        NowPlayingQuickActionsRow(
            playbackState = playbackState,
            isFavorite = isFavorite,
            activeAccent = AureoMint,
            circleContainer = false,
            callbacks = callbacks,
            haptics = haptics
        )
    }
}

@Composable
private fun CircularAureoRingLayout(
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    dynAccent: Color,
    dynTitleTint: Color,
    goldPrimary: Color,
    goldSecondary: Color,
    subtitleColor: Color,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    animatedSwipeX: Float,
    gestureModifier: Modifier,
    callbacks: NowPlayingRenderCallbacks,
    haptics: LumaHapticsController,
    topBarContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        topBarContent()

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val ringSize = minOf(maxWidth * 0.90f, maxHeight * 0.94f).coerceIn(228.dp, 336.dp)
            CircularRingSeekBar(
                ringSize = ringSize,
                artUri = playbackState.currentArtUri,
                title = playbackState.currentTitle,
                progressFlow = progressFlow,
                fallbackDurationMs = playbackState.durationMs,
                goldStart = goldSecondary,
                goldEnd = goldPrimary,
                remainingArcColor = AureoCyan,
                animatedSwipeX = animatedSwipeX,
                gestureModifier = gestureModifier,
                onSeekTo = callbacks.onSeekTo,
                onExpandArtwork = {
                    haptics.tick()
                    callbacks.onExpandArtwork()
                }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        NowPlayingTitleArtistBlock(
            title = playbackState.currentTitle,
            subtitle = playbackState.currentSubtitle,
            titleColor = dynTitleTint,
            subtitleColor = subtitleColor
        )

        Spacer(modifier = Modifier.height(10.dp))

        NowPlayingTransportRow(
            playbackState = playbackState,
            goldStart = goldPrimary,
            goldEnd = goldSecondary,
            activeAccent = dynAccent,
            buttonContrast = Color.White,
            haptics = haptics,
            onToggleShuffle = callbacks.onToggleShuffle,
            onPrevious = callbacks.onPrevious,
            onTogglePlayPause = callbacks.onTogglePlayPause,
            onNext = callbacks.onNext,
            onCycleRepeat = callbacks.onCycleRepeat,
            onSwipeDirectionChange = callbacks.onSwipeDirectionChange
        )

        Spacer(modifier = Modifier.height(8.dp))

        NowPlayingQuickJumpSpeedRow(
            audiobookSpeed = audiobookSpeed,
            accentColor = AureoMint,
            onSeekBy = callbacks.onSeekBy,
            onOpenBookmarks = callbacks.onOpenBookmarks,
            haptics = haptics
        )

        ReplayGainTag(replayGainEnabled, playbackState.currentReplayGainDb, dynAccent)

        Spacer(modifier = Modifier.height(10.dp))

        NowPlayingQuickActionsRow(
            playbackState = playbackState,
            isFavorite = isFavorite,
            activeAccent = AureoMint,
            circleContainer = false,
            callbacks = callbacks,
            haptics = haptics
        )
    }
}

@Composable
internal fun CircularRingSeekBar(
    ringSize: Dp,
    artUri: android.net.Uri?,
    title: String,
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    goldStart: Color,
    goldEnd: Color,
    remainingArcColor: Color,
    animatedSwipeX: Float,
    gestureModifier: Modifier,
    onSeekTo: (Long) -> Unit,
    onExpandArtwork: () -> Unit
) {
    val effects = LocalLumaEffects.current
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val progress by progressFlow.collectAsState()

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
        label = "ring_seek_progress"
    )

    // 270° open-bottom ring: starts at 135° (7:30 bottom-left), sweeps +270° clockwise to 45° (4:30 bottom-right)
    val startAngleDeg = 135f
    val totalSweepDeg = 270f

    fun angleFractionFromOffset(offset: Offset, boxWidth: Float, boxHeight: Float): Float? {
        val cx = boxWidth / 2f
        val cy = boxHeight / 2f
        val dx = offset.x - cx
        val dy = offset.y - cy
        val dist = kotlin.math.sqrt(dx * dx + dy * dy)
        val outerR = minOf(boxWidth, boxHeight) / 2f
        // Only engage ring touch near the ring circumference (not inside central artwork tap zone)
        if (dist < outerR * 0.62f || dist > outerR * 1.2f) return null
        var angleDeg = (atan2(dy, dx) * 180f / PI.toFloat() + 360f) % 360f
        // Map 135°..360° -> 0..225°, and 0°..45° -> 225..270°
        val rel = if (angleDeg >= startAngleDeg) {
            angleDeg - startAngleDeg
        } else if (angleDeg <= 45f) {
            (360f - startAngleDeg) + angleDeg
        } else {
            // In the bottom 90° opening (45°..135°): clamp to nearest endpoint
            if (angleDeg < 90f) totalSweepDeg else 0f
        }
        return (rel / totalSweepDeg).coerceIn(0f, 1f)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(ringSize)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = angleFractionFromOffset(offset, size.width.toFloat(), size.height.toFloat())
                        if (frac != null) {
                            haptics.tick()
                            latestOnSeekTo((frac * latestTotalMs).toLong())
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val frac = angleFractionFromOffset(offset, size.width.toFloat(), size.height.toFloat())
                            if (frac != null) {
                                isSeeking = true
                                seekFraction = frac
                                haptics.tick()
                            }
                        },
                        onDragEnd = {
                            if (isSeeking) {
                                latestOnSeekTo((seekFraction * latestTotalMs).toLong())
                                isSeeking = false
                            }
                        },
                        onDragCancel = { isSeeking = false },
                        onDrag = { change, _ ->
                            if (isSeeking) {
                                change.consume()
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = change.position.x - cx
                                val dy = change.position.y - cy
                                val angleDeg = (atan2(dy, dx) * 180f / PI.toFloat() + 360f) % 360f
                                val rel = if (angleDeg >= startAngleDeg) {
                                    angleDeg - startAngleDeg
                                } else if (angleDeg <= 45f) {
                                    (360f - startAngleDeg) + angleDeg
                                } else if (angleDeg < 90f) totalSweepDeg else 0f
                                seekFraction = (rel / totalSweepDeg).coerceIn(0f, 1f)
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 6.5.dp.toPx()
                val pad = 12.dp.toPx()
                val arcRectSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                val arcTopLeft = Offset(pad, pad)
                val radius = arcRectSize.width / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                // Soft outer ambient glow
                drawArc(
                    color = goldEnd.copy(alpha = 0.14f),
                    startAngle = startAngleDeg,
                    sweepAngle = totalSweepDeg,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcRectSize,
                    style = Stroke(width = strokeW * 2.4f, cap = StrokeCap.Round)
                )

                // Remaining cool slate-cyan track arc
                drawArc(
                    color = remainingArcColor.copy(alpha = 0.42f),
                    startAngle = startAngleDeg,
                    sweepAngle = totalSweepDeg,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcRectSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )

                // Played golden arc
                val playedSweep = (totalSweepDeg * smoothProgress).coerceAtLeast(1.5f)
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(goldStart, goldEnd, AureoGoldLight, goldStart),
                        center = center
                    ),
                    startAngle = startAngleDeg,
                    sweepAngle = playedSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcRectSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )

                // Glowing thumb knob at current arc angle
                val thumbAngleRad = ((startAngleDeg + playedSweep) * PI / 180.0)
                val tx = center.x + (radius * cos(thumbAngleRad)).toFloat()
                val ty = center.y + (radius * sin(thumbAngleRad)).toFloat()
                val thumbCenter = Offset(tx, ty)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(goldEnd.copy(alpha = 0.65f), Color.Transparent),
                        center = thumbCenter,
                        radius = 18.dp.toPx()
                    ),
                    radius = 18.dp.toPx(),
                    center = thumbCenter
                )
                drawCircle(
                    color = Color.White,
                    radius = if (isSeeking) 8.5.dp.toPx() else 7.dp.toPx(),
                    center = thumbCenter
                )
                drawCircle(
                    color = goldEnd,
                    radius = if (isSeeking) 8.5.dp.toPx() else 7.dp.toPx(),
                    center = thumbCenter,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }

            // Inner Circular Album Art
            Box(
                modifier = Modifier
                    .size(ringSize * 0.77f)
                    .then(gestureModifier)
                    .graphicsLayer {
                        translationX = animatedSwipeX * 0.65f
                        alpha = (1f - abs(animatedSwipeX) / 720f).coerceIn(0.68f, 1f)
                    }
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                    .clickable(onClick = onExpandArtwork)
            ) {
                ArtworkThumbnail(
                    artUri = artUri,
                    title = title,
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = ringSize,
                    targetSizeDp = 280.dp,
                    enableCrossfade = true
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Timestamps aligned cleanly below the left/right ring endpoints
        val displayMs = if (isSeeking) (seekFraction * totalMs).toLong() else progress.positionMs
        Row(
            modifier = Modifier
                .width(ringSize * 0.86f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(displayMs),
                color = if (isSeeking) goldEnd else palette.textSecondary,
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
}

@Composable
internal fun WaveformScrubberBar(
    waveSamples: List<Float>,
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    playedStartColor: Color,
    playedEndColor: Color,
    unplayedColor: Color,
    onSeekTo: (Long) -> Unit
) {
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val progress by progressFlow.collectAsState()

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
        label = "wave_seek_progress"
    )

    val displayMs = if (isSeeking) (seekFraction * totalMs).toLong() else progress.positionMs

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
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
                    onDragCancel = { isSeeking = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        seekFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h / 2f
            val count = waveSamples.size.coerceAtLeast(12)
            val step = w / count.toFloat()
            val barWidth = (step * 0.46f).coerceIn(1.8.dp.toPx(), 3.6.dp.toPx())
            val progressX = (w * smoothProgress).coerceIn(0f, w)

            // Subtle harmonic ribbon behind bars (static track motif)
            val ribbonPath = Path()
            for (i in 0..48) {
                val t = i / 48f
                val x = t * w
                val y = cy - sin(t * PI * 3.0).toFloat() * (h * 0.24f)
                if (i == 0) ribbonPath.moveTo(x, y) else ribbonPath.lineTo(x, y)
            }
            drawPath(
                path = ribbonPath,
                color = Color.White.copy(alpha = 0.08f),
                style = Stroke(width = 1.dp.toPx())
            )

            // Vertical symmetrical waveform bars
            for (i in 0 until count) {
                val amp = waveSamples[i].coerceIn(0.10f, 1f)
                val x = (i + 0.5f) * step
                val halfBarH = (h * 0.42f * amp).coerceAtLeast(3.dp.toPx())
                val isPlayed = x <= progressX

                val barColor = if (isPlayed) {
                    val t = if (progressX > 1f) (x / progressX).coerceIn(0f, 1f) else 0f
                    lerp(playedStartColor, playedEndColor, t)
                } else {
                    unplayedColor.copy(alpha = 0.42f)
                }

                if (isPlayed) {
                    drawLine(
                        color = playedEndColor.copy(alpha = 0.22f),
                        start = Offset(x, cy - halfBarH - 2.dp.toPx()),
                        end = Offset(x, cy + halfBarH + 2.dp.toPx()),
                        strokeWidth = barWidth * 1.9f,
                        cap = StrokeCap.Round
                    )
                }

                drawLine(
                    color = barColor,
                    start = Offset(x, cy - halfBarH),
                    end = Offset(x, cy + halfBarH),
                    strokeWidth = barWidth,
                    cap = StrokeCap.Round
                )
            }

            // Active Playhead vertical line + glowing orb
            drawLine(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, Color.White, Color.Transparent)
                ),
                start = Offset(progressX, cy - h * 0.44f),
                end = Offset(progressX, cy + h * 0.44f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(playedEndColor.copy(alpha = 0.72f), Color.Transparent),
                    center = Offset(progressX, cy),
                    radius = 15.dp.toPx()
                ),
                radius = 15.dp.toPx(),
                center = Offset(progressX, cy)
            )
            drawCircle(
                color = Color.White,
                radius = if (isSeeking) 7.dp.toPx() else 5.5.dp.toPx(),
                center = Offset(progressX, cy)
            )
        }

        // Elapsed & total duration pill badges integrated over wave edges
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0E161E).copy(alpha = 0.74f))
                .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = formatDuration(displayMs),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0E161E).copy(alpha = 0.74f))
                .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = formatDuration(totalMs.takeIf { fallbackDurationMs > 0L || progress.durationMs > 0L } ?: 0L),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
internal fun NowPlayingHorizontalSeekBar(
    progressFlow: StateFlow<PlaybackProgress>,
    fallbackDurationMs: Long,
    activeStartColor: Color,
    activeEndColor: Color,
    forceDarkSurface: Boolean = false,
    onSeekTo: (Long) -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val glassMode = effects.effectiveGlassMode
    val progress by progressFlow.collectAsState()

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
        label = "np_seek_progress"
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (isSeeking) 1.24f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "np_thumb_scale"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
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
                        onDragCancel = { isSeeking = false },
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
                    .height(28.dp)
            ) {
                val w = size.width
                val h = size.height
                val cy = h / 2f
                val capsuleH = if (glassMode == LiquidGlassMode.OFF) 7.dp.toPx() else 8.5.dp.toPx()
                val capsuleTop = cy - capsuleH / 2f
                val capsuleR = CornerRadius(capsuleH / 2f, capsuleH / 2f)
                val pad = 7.dp.toPx()
                val usableW = (w - pad * 2f).coerceAtLeast(10f)
                val progressX = pad + usableW * smoothProgress.coerceIn(0f, 1f)

                drawRoundRect(
                    color = Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.30f),
                    topLeft = Offset(0f, capsuleTop),
                    size = Size(w, capsuleH),
                    cornerRadius = capsuleR
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.20f),
                    topLeft = Offset(0f, capsuleTop),
                    size = Size(w, capsuleH),
                    cornerRadius = capsuleR,
                    style = Stroke(width = 0.8.dp.toPx())
                )

                val fillW = progressX.coerceIn(0f, w)
                if (fillW > 2f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(activeStartColor.copy(alpha = 0.78f), activeEndColor),
                            startX = 0f,
                            endX = fillW.coerceAtLeast(12f)
                        ),
                        topLeft = Offset(0f, capsuleTop),
                        size = Size(fillW, capsuleH),
                        cornerRadius = capsuleR
                    )
                }

                val thumbR = 7.5.dp.toPx() * thumbScale
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(activeEndColor.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(progressX, cy),
                        radius = thumbR * 2.2f
                    ),
                    radius = thumbR * 2.2f,
                    center = Offset(progressX, cy)
                )
                drawCircle(
                    color = Color.White,
                    radius = thumbR,
                    center = Offset(progressX, cy)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val displayMs = if (isSeeking) (seekFraction * totalMs).toLong() else progress.positionMs
            Text(
                text = formatDuration(displayMs),
                color = when {
                    isSeeking -> activeEndColor
                    forceDarkSurface -> Color.White.copy(alpha = 0.84f)
                    else -> palette.textSecondary
                },
                fontSize = 11.5.sp,
                fontWeight = if (isSeeking) FontWeight.Bold else FontWeight.Medium
            )
            Text(
                text = formatDuration(totalMs.takeIf { fallbackDurationMs > 0L || progress.durationMs > 0L } ?: 0L),
                color = if (forceDarkSurface) Color.White.copy(alpha = 0.62f) else palette.textMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
internal fun NowPlayingTitleArtistBlock(
    title: String,
    subtitle: String,
    titleColor: Color,
    subtitleColor: Color
) {
    val effects = LocalLumaEffects.current
    AnimatedContent(
        targetState = Pair(title, subtitle),
        transitionSpec = {
            val dur = effects.duration(240)
            if (!effects.effectiveAnimations) {
                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
            } else {
                (slideInVertically(tween(dur)) { it / 4 } + fadeIn(tween(dur)))
                    .togetherWith(slideOutVertically(tween(dur)) { -it / 4 } + fadeOut(tween(dur / 2)))
            }
        },
        label = "np_title_artist"
    ) { (t, sub) ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = t.ifBlank { "Sin pista seleccionada" },
                color = titleColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sub.ifBlank { "Aureo Player" },
                color = subtitleColor,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun NowPlayingTransportRow(
    playbackState: PlaybackUiState,
    goldStart: Color,
    goldEnd: Color,
    activeAccent: Color,
    buttonContrast: Color,
    haptics: LumaHapticsController,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSwipeDirectionChange: (Int) -> Unit,
    playSize: Dp = 66.dp,
    forceDarkSurface: Boolean = false
) {
    val effects = LocalLumaEffects.current
    val palette = LocalLumaPalette.current

    val shuffleScale by animateFloatAsState(
        targetValue = if (playbackState.shuffleEnabled && effects.effectiveAnimations) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "np_shuffle_scale"
    )
    val repeatRotation by animateFloatAsState(
        targetValue = when (playbackState.repeatMode) {
            RepeatMode.OFF -> 0f
            RepeatMode.ALL -> 180f
            RepeatMode.ONE -> 360f
        },
        animationSpec = tween(durationMillis = effects.duration(320), easing = FastOutSlowInEasing),
        label = "np_repeat_rot"
    )

    val shouldPulsePlayAura = playbackState.isPlaying && effects.effectiveAnimations && effects.effectiveLighting
    val playPulse = if (shouldPulsePlayAura) {
        val infinitePulse = rememberInfiniteTransition(label = "np_play_aura")
        val anim by infinitePulse.animateFloat(
            initialValue = 1f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = AnimationRepeatMode.Reverse
            ),
            label = "np_play_pulse"
        )
        anim
    } else 1f

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Shuffle Button with clear ON/OFF highlight indicator
        Box(
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer {
                    scaleX = shuffleScale
                    scaleY = shuffleScale
                }
                .clip(CircleShape)
                .then(
                    if (playbackState.shuffleEnabled) {
                        Modifier
                            .background(AureoMint.copy(alpha = 0.20f))
                            .border(1.dp, AureoMint.copy(alpha = 0.65f), CircleShape)
                    } else Modifier
                )
                .clickable {
                    haptics.tick()
                    onToggleShuffle()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = if (playbackState.shuffleEnabled) "Aleatorio activado" else "Aleatorio desactivado",
                tint = if (playbackState.shuffleEnabled) AureoMint else {
                    if (forceDarkSurface) Color.White.copy(alpha = 0.65f) else palette.textMuted
                },
                modifier = Modifier.size(21.dp)
            )
            if (playbackState.shuffleEnabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(AureoMint)
                )
            }
        }

        IconButton(
            onClick = {
                onSwipeDirectionChange(-1)
                haptics.tick()
                onPrevious()
            },
            modifier = Modifier.size(46.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Canción anterior",
                tint = if (forceDarkSurface) Color.White else palette.textPrimary,
                modifier = Modifier.size(31.dp)
            )
        }

        // Signature Aureo Golden Play/Pause Button with concentric soft translucent halo
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(playSize + 24.dp)
                    .graphicsLayer {
                        scaleX = playPulse
                        scaleY = playPulse
                    }
                    .clip(CircleShape)
                    .background(goldStart.copy(alpha = if (playbackState.isPlaying) 0.14f else 0.08f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(playSize + 12.dp)
                    .clip(CircleShape)
                    .background(goldStart.copy(alpha = if (playbackState.isPlaying) 0.22f else 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(playSize)
                    .shadow(16.dp, CircleShape, ambientColor = goldStart, spotColor = goldEnd)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(goldStart, goldEnd)))
                    .border(1.2.dp, Color.White.copy(alpha = 0.50f), CircleShape)
                    .clickable {
                        haptics.impact()
                        onTogglePlayPause()
                    },
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = playbackState.isPlaying,
                    transitionSpec = {
                        (scaleIn(tween(effects.duration(160)), initialScale = 0.72f) + fadeIn(tween(effects.duration(130))))
                            .togetherWith(scaleOut(tween(effects.duration(110))) + fadeOut(tween(effects.duration(110))))
                    },
                    label = "np_play_pause_icon"
                ) { playing ->
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "Pausar" else "Reproducir",
                        tint = if (palette.isDark) Color.White else buttonContrast,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        IconButton(
            onClick = {
                onSwipeDirectionChange(1)
                haptics.tick()
                onNext()
            },
            modifier = Modifier.size(46.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Siguiente canción",
                tint = if (forceDarkSurface) Color.White else palette.textPrimary,
                modifier = Modifier.size(31.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(42.dp)
                .graphicsLayer { rotationZ = repeatRotation }
                .clip(CircleShape)
                .then(
                    if (playbackState.repeatMode != RepeatMode.OFF) {
                        Modifier
                            .background(activeAccent.copy(alpha = 0.16f))
                            .border(1.dp, activeAccent.copy(alpha = 0.52f), CircleShape)
                    } else Modifier
                )
                .clickable {
                    haptics.tick()
                    onCycleRepeat()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (playbackState.repeatMode == RepeatMode.ONE) {
                    Icons.Rounded.RepeatOne
                } else {
                    Icons.Rounded.Repeat
                },
                contentDescription = "Repetir",
                tint = if (playbackState.repeatMode != RepeatMode.OFF) activeAccent else {
                    if (forceDarkSurface) Color.White.copy(alpha = 0.65f) else palette.textMuted
                },
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
internal fun NowPlayingQuickJumpSpeedRow(
    audiobookSpeed: Float,
    accentColor: Color,
    onSeekBy: ((Long) -> Unit)?,
    onOpenBookmarks: (() -> Unit)?,
    haptics: LumaHapticsController,
    forceDarkSurface: Boolean = false
) {
    if (onSeekBy == null && onOpenBookmarks == null) return
    val palette = LocalLumaPalette.current
    val useDarkTint = forceDarkSurface || palette.isDark
    val pillBg = Color.White.copy(alpha = if (useDarkTint) 0.06f else 0.48f)
    val pillBorder = Color.White.copy(alpha = if (useDarkTint) 0.16f else 0.40f)
    val pillTextColor = if (forceDarkSurface) Color.White else palette.textPrimary
    val speedLabel = if (abs(audiobookSpeed * 10f - (audiobookSpeed * 10f).toInt().toFloat()) < 0.05f) {
        String.format(Locale.US, "%.1fx", audiobookSpeed)
    } else {
        String.format(Locale.US, "%.2fx", audiobookSpeed)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onSeekBy != null) {
            listOf(-30_000L to "-30s", -15_000L to "-15s").forEach { (delta, label) ->
                Text(
                    text = label,
                    color = pillTextColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.tick()
                            onSeekBy(delta)
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }

        Text(
            text = "$speedLabel · Marcadores",
            color = accentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = 0.14f))
                .border(1.dp, accentColor.copy(alpha = 0.58f), RoundedCornerShape(12.dp))
                .clickable(enabled = onOpenBookmarks != null) {
                    haptics.tick()
                    onOpenBookmarks?.invoke()
                }
                .padding(horizontal = 11.dp, vertical = 5.dp)
        )

        if (onSeekBy != null) {
            listOf(15_000L to "+15s", 30_000L to "+30s").forEach { (delta, label) ->
                Text(
                    text = label,
                    color = pillTextColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.tick()
                            onSeekBy(delta)
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
internal fun NowPlayingVolumeRow(
    volume: Float,
    activeStartColor: Color,
    activeEndColor: Color,
    forceDarkSurface: Boolean = false,
    onVolumeChange: (Float) -> Unit
) {
    val palette = LocalLumaPalette.current
    val latestOnVolumeChange by rememberUpdatedState(onVolumeChange)
    val clampedVol = volume.coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.VolumeDown,
            contentDescription = "Bajar volumen",
            tint = if (forceDarkSurface) Color.White.copy(alpha = 0.72f) else palette.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(26.dp)
                .padding(horizontal = 8.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        latestOnVolumeChange((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        latestOnVolumeChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
            ) {
                val w = size.width
                val cy = size.height / 2f
                val trackH = 7.dp.toPx()
                val top = cy - trackH / 2f
                val r = CornerRadius(trackH / 2f, trackH / 2f)
                val knobX = (w * clampedVol).coerceIn(6.dp.toPx(), w - 6.dp.toPx())

                drawRoundRect(
                    color = Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.30f),
                    topLeft = Offset(0f, top),
                    size = Size(w, trackH),
                    cornerRadius = r
                )
                if (knobX > 2f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(activeStartColor, activeEndColor)),
                        topLeft = Offset(0f, top),
                        size = Size(knobX, trackH),
                        cornerRadius = r
                    )
                }
                drawCircle(
                    color = activeEndColor,
                    radius = 7.dp.toPx(),
                    center = Offset(knobX, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = 7.dp.toPx(),
                    center = Offset(knobX, cy),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.VolumeUp,
            contentDescription = "Subir volumen",
            tint = if (forceDarkSurface) Color.White.copy(alpha = 0.72f) else palette.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
internal fun NowPlayingQuickActionsRow(
    playbackState: PlaybackUiState,
    isFavorite: Boolean,
    activeAccent: Color,
    circleContainer: Boolean,
    callbacks: NowPlayingRenderCallbacks,
    haptics: LumaHapticsController,
    forceDarkSurface: Boolean = false
) {
    val effects = LocalLumaEffects.current
    var favPulse by remember { mutableStateOf(false) }
    LaunchedEffect(favPulse) {
        if (favPulse) {
            kotlinx.coroutines.delay(200L)
            favPulse = false
        }
    }
    val favScale by animateFloatAsState(
        targetValue = if (favPulse && effects.effectiveAnimations) 1.30f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "np_fav_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NowPlayingQuickActionItem(
            icon = Icons.Rounded.Timer,
            label = if (playbackState.sleepTimer.active) "${(playbackState.sleepTimer.remainingSeconds / 60) + 1}m" else null,
            active = playbackState.sleepTimer.active,
            activeTint = activeAccent,
            circleContainer = circleContainer,
            forceDarkSurface = forceDarkSurface,
            onClick = {
                haptics.tick()
                callbacks.onOpenTimer()
            }
        )
        NowPlayingQuickActionItem(
            icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            active = isFavorite,
            activeTint = activeAccent,
            iconScale = favScale,
            circleContainer = circleContainer,
            forceDarkSurface = forceDarkSurface,
            onClick = {
                favPulse = true
                haptics.impact()
                callbacks.onToggleFavorite()
            }
        )
        NowPlayingQuickActionItem(
            icon = Icons.Rounded.QueueMusic,
            label = playbackState.queue.takeIf { it.isNotEmpty() }?.size?.toString(),
            active = false,
            activeTint = activeAccent,
            circleContainer = circleContainer,
            forceDarkSurface = forceDarkSurface,
            onClick = {
                haptics.tick()
                callbacks.onOpenQueue()
            }
        )
        NowPlayingQuickActionItem(
            icon = Icons.Rounded.Equalizer,
            active = false,
            activeTint = activeAccent,
            circleContainer = circleContainer,
            forceDarkSurface = forceDarkSurface,
            onClick = {
                haptics.tick()
                callbacks.onOpenEqualizer()
            }
        )
        if (playbackState.currentContentUri != null) {
            NowPlayingQuickActionItem(
                icon = Icons.Rounded.Share,
                active = false,
                activeTint = activeAccent,
                circleContainer = circleContainer,
                forceDarkSurface = forceDarkSurface,
                onClick = {
                    haptics.tick()
                    callbacks.onShare()
                }
            )
        }
    }
}

@Composable
private fun NowPlayingQuickActionItem(
    icon: ImageVector,
    active: Boolean,
    activeTint: Color,
    circleContainer: Boolean,
    label: String? = null,
    iconScale: Float = 1f,
    forceDarkSurface: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val baseModifier = if (circleContainer) {
        Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (active) 0.14f else 0.08f))
            .border(
                1.dp,
                if (active) activeTint.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.18f),
                CircleShape
            )
    } else {
        Modifier
            .size(44.dp)
            .clip(CircleShape)
    }

    Box(
        modifier = baseModifier.clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    active -> activeTint
                    forceDarkSurface -> Color.White
                    else -> palette.textPrimary
                },
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            if (label != null) {
                Text(
                    text = label,
                    color = when {
                        active -> activeTint
                        forceDarkSurface -> Color.White.copy(alpha = 0.78f)
                        else -> palette.textSecondary
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 10.sp
                )
            }
        }
    }
}

@Composable
private fun ExpandCoverCornerButton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(10.dp)
            .size(30.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.44f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Fullscreen,
            contentDescription = "Ampliar portada",
            tint = Color.White.copy(alpha = 0.88f),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ReplayGainTag(
    replayGainEnabled: Boolean,
    replayGainDb: Float?,
    accent: Color
) {
    if (replayGainEnabled && replayGainDb != null) {
        Text(
            text = "ReplayGain activo: ${String.format(Locale.US, "%+.1f", replayGainDb)} dB",
            color = accent.copy(alpha = 0.88f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 1.dp)
        )
    }
}

private fun artworkTransitionSpec(
    animationsEnabled: Boolean,
    dur: Int,
    swipeDirection: Int
): androidx.compose.animation.AnimatedContentTransitionScope<Triple<Long?, android.net.Uri?, String>>.() -> androidx.compose.animation.ContentTransform = {
    if (!animationsEnabled) {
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
}

/**
 * Generates deterministic decorative waveform heights from track metadata only.
 * Strictly zero FFT, zero PCM sampling, and zero real-time audio analysis.
 */
internal fun buildDeterministicWaveSamples(
    mediaId: Long?,
    title: String,
    durationMs: Long,
    count: Int = 64
): List<Float> {
    var seed = ((mediaId ?: 17L) * 6364136223846793005L) xor
        (title.hashCode().toLong() shl 17) xor
        (durationMs * 1442695040888963407L)
    if (seed == 0L) seed = 0x9E3779B97F4A7C15UL.toLong()

    val result = ArrayList<Float>(count)
    for (i in 0 until count) {
        seed = seed * 6364136223846793005L + 1442695040888963407L
        val rand = ((seed ushr 33) and 0xFFFFL).toFloat() / 65535f
        val norm = i.toFloat() / (count - 1).coerceAtLeast(1).toFloat()
        val macroEnvelope = 0.42f + 0.44f * abs(sin(norm * PI * 2.6 + (seed and 7L) * 0.2).toFloat())
        val microPulse = if (i % 2 == 0) 0.16f else 0.04f
        val value = (macroEnvelope * (0.55f + 0.50f * rand) + microPulse).coerceIn(0.14f, 1.0f)
        result.add(value)
    }
    return result
}
