package com.xanderai.lumaplayer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.NowPlayingStyle
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.RepeatMode
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import com.xanderai.lumaplayer.ui.theme.defaultDynamicPaletteFor
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction

@Composable
internal fun NowPlayingGalleryDialog(
    activeStyle: NowPlayingStyle,
    playbackState: PlaybackUiState,
    progressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    dynamicPalette: DynamicArtworkPalette? = null,
    audiobookSpeed: Float = 1.0f,
    replayGainEnabled: Boolean = false,
    initialPreviewStyle: NowPlayingStyle? = null,
    onApplyStyle: (NowPlayingStyle) -> Unit,
    onResetToDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    val scope = rememberCoroutineScope()
    val settingsAccent = if (palette.isDark) AureoPalette.GoldLight else palette.accentPrimary

    val styles = remember { NowPlayingStyle.entries }
    val startStyle = initialPreviewStyle ?: activeStyle
    val initialIndex = remember(startStyle, styles) {
        styles.indexOf(startStyle).coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { styles.size }
    )

    val currentIndex = pagerState.currentPage.coerceIn(0, styles.lastIndex)
    val currentStyle = styles[currentIndex]
    val isCurrentlyApplied = activeStyle == currentStyle
    val isDefaultActive = activeStyle == NowPlayingStyle.DEFAULT

    // Interactive mode lets the user test Play/Pause/Seek/Shuffle/Favorite on the centered
    // real NowPlayingStyleStage without touching real Media3 playback or conflicting with pager swipes.
    var interactiveMode by remember { mutableStateOf(false) }
    LaunchedEffect(pagerState.currentPage) {
        interactiveMode = false
    }

    // Shared local preview state so browsing all 6 designs never allocates extra flows or restarts audio.
    val sourceProgress by progressFlow.collectAsState()
    val hasActiveTrack = playbackState.currentMediaId != null && playbackState.currentTitle.isNotBlank()

    var previewPlaying by remember(playbackState.currentMediaId) {
        mutableStateOf(if (hasActiveTrack) playbackState.isPlaying else true)
    }
    var previewShuffle by remember(playbackState.currentMediaId) {
        mutableStateOf(playbackState.shuffleEnabled)
    }
    var previewRepeat by remember(playbackState.currentMediaId) {
        mutableStateOf(playbackState.repeatMode)
    }
    var previewVolume by remember(playbackState.currentMediaId) {
        mutableFloatStateOf(if (hasActiveTrack) playbackState.volume else 0.85f)
    }
    var previewFavorite by remember(playbackState.currentMediaId, isFavorite) {
        mutableStateOf(isFavorite)
    }

    val previewDurationMs = remember(hasActiveTrack, playbackState.durationMs, sourceProgress.durationMs) {
        if (hasActiveTrack) {
            sourceProgress.durationMs.takeIf { it > 0L }
                ?: playbackState.durationMs.takeIf { it > 0L }
                ?: 202_000L
        } else {
            202_000L
        }
    }
    val initialPreviewPosMs = remember(hasActiveTrack, sourceProgress.positionMs, previewDurationMs) {
        if (hasActiveTrack) sourceProgress.positionMs.coerceIn(0L, previewDurationMs) else 79_000L
    }
    val previewProgressFlow = remember(playbackState.currentMediaId) {
        MutableStateFlow(PlaybackProgress(positionMs = initialPreviewPosMs, durationMs = previewDurationMs))
    }

    val previewPlaybackState = remember(
        hasActiveTrack,
        playbackState,
        previewPlaying,
        previewShuffle,
        previewRepeat,
        previewVolume,
        previewDurationMs
    ) {
        if (hasActiveTrack) {
            playbackState.copy(
                isPlaying = previewPlaying,
                shuffleEnabled = previewShuffle,
                repeatMode = previewRepeat,
                volume = previewVolume,
                durationMs = previewDurationMs
            )
        } else {
            PlaybackUiState(
                currentMediaId = -1L,
                currentTitle = "La Locura Está en Mí",
                currentSubtitle = "Santaflow, Porta, Eneyser",
                isPlaying = previewPlaying,
                shuffleEnabled = previewShuffle,
                repeatMode = previewRepeat,
                volume = previewVolume,
                durationMs = previewDurationMs
            )
        }
    }

    val fallbackDynamic = remember(palette) { defaultDynamicPaletteFor(palette) }
    val activeDynamic = dynamicPalette?.takeIf { it.hasArtwork && hasActiveTrack } ?: fallbackDynamic

    val previewCallbacks = remember(previewDurationMs, previewProgressFlow) {
        NowPlayingRenderCallbacks(
            onTogglePlayPause = { previewPlaying = !previewPlaying },
            onNext = {},
            onPrevious = {},
            onSeekTo = { target ->
                val clamped = target.coerceIn(0L, previewDurationMs)
                previewProgressFlow.value = PlaybackProgress(clamped, previewDurationMs)
            },
            onVolumeChange = { v -> previewVolume = v.coerceIn(0f, 1f) },
            onToggleShuffle = { previewShuffle = !previewShuffle },
            onCycleRepeat = {
                previewRepeat = when (previewRepeat) {
                    RepeatMode.OFF -> RepeatMode.ALL
                    RepeatMode.ALL -> RepeatMode.ONE
                    RepeatMode.ONE -> RepeatMode.OFF
                }
            },
            onToggleFavorite = { previewFavorite = !previewFavorite },
            onOpenQueue = {},
            onOpenEqualizer = {},
            onOpenTimer = {},
            onShare = {},
            onSeekBy = { delta ->
                val cur = previewProgressFlow.value.positionMs
                val next = (cur + delta).coerceIn(0L, previewDurationMs)
                previewProgressFlow.value = PlaybackProgress(next, previewDurationMs)
            },
            onOpenBookmarks = {}
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(isDark = palette.isDark)
        BackHandler(onBack = onDismiss)

        val safePadding = rememberGallerySafePadding()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.backgroundTop,
                            palette.backgroundMid,
                            palette.backgroundBottom
                        )
                    )
                )
        ) {
            // Subtle ambient radial sheen matching Liquid Glass Aureo identity
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AureoPalette.GoldAmbient.copy(alpha = if (palette.isDark) 0.22f else 0.10f),
                                AureoPalette.GoldRich.copy(alpha = if (palette.isDark) 0.08f else 0.05f),
                                Color.Transparent
                            ),
                            radius = 960f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(safePadding)
            ) {
                // Always-visible top bar: Volver | Style Name & Badge | Aplicar diseño
                GalleryTopActionBar(
                    title = currentStyle.title,
                    subtitle = buildString {
                        append(currentStyle.badge)
                        if (isCurrentlyApplied) append(" · Activo")
                    },
                    applyLabel = "Aplicar diseño",
                    appliedLabel = "Aplicado",
                    isApplied = isCurrentlyApplied,
                    settingsAccent = settingsAccent,
                    haptics = haptics,
                    onBack = onDismiss,
                    onApply = { onApplyStyle(currentStyle) }
                )

                // Protagonist Horizontal Carousel displaying real NowPlayingStyleStage previews
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val availableWidth = maxWidth
                    val availableHeight = maxHeight
                    val isCompactHeight = availableHeight < 420.dp

                    val maxCardWidth = (availableWidth * 0.64f).coerceIn(186.dp, 318.dp)
                    val cardHeight = (availableHeight - 16.dp).coerceAtLeast(280.dp)
                    // Keep realistic smartphone proportion while letting neighboring blades peek clearly on both sides
                    val phoneWidthFromHeight = (cardHeight.value * 0.54f).dp
                    val cardWidth = minOf(maxCardWidth, phoneWidthFromHeight.coerceAtLeast(178.dp))
                    val horizontalContentPadding = ((availableWidth - cardWidth) / 2f).coerceAtLeast(28.dp)

                    val carouselBlock: @Composable (Modifier, Dp, Dp) -> Unit = { blockModifier, cW, cH ->
                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = !interactiveMode,
                            contentPadding = PaddingValues(horizontal = horizontalContentPadding),
                            pageSpacing = (-6).dp,
                            beyondViewportPageCount = 2,
                            key = { idx -> styles[idx].id },
                            modifier = blockModifier
                        ) { page ->
                            val style = styles[page]
                            val isItemApplied = activeStyle == style
                            val signedOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            val absOffset = abs(signedOffset).coerceIn(0f, 1.5f)
                            val clampedOffset = absOffset.coerceAtMost(1f)
                            val allowMotion = effects.effectiveAnimations && !effects.reducedMotion

                            val cardScale = if (allowMotion) {
                                lerpFloat(1f, 0.77f, clampedOffset)
                            } else {
                                if (page == currentIndex) 1f else 0.88f
                            }
                            val cardAlpha = if (allowMotion) {
                                lerpFloat(1f, 0.58f, clampedOffset)
                            } else {
                                if (page == currentIndex) 1f else 0.70f
                            }
                            val cardRotationY = if (allowMotion) {
                                (signedOffset * -24f).coerceIn(-28f, 28f)
                            } else {
                                0f
                            }

                            // Render the real NowPlayingStyleStage for the active protagonist (and
                            // incoming neighbor during swipe) while keeping off-center cards lightweight.
                            val renderFullStage = page == pagerState.currentPage ||
                                page == pagerState.settledPage ||
                                absOffset < 0.86f

                            NowPlayingCarouselCard(
                                style = style,
                                isActive = isItemApplied,
                                isCurrentPage = page == currentIndex,
                                renderFullStage = renderFullStage,
                                interactiveMode = interactiveMode && page == currentIndex,
                                cardWidth = cW,
                                cardHeight = cH,
                                previewPlaybackState = previewPlaybackState,
                                previewProgressFlow = previewProgressFlow,
                                isFavorite = previewFavorite,
                                activeDynamic = activeDynamic,
                                audiobookSpeed = audiobookSpeed,
                                replayGainEnabled = replayGainEnabled,
                                callbacks = previewCallbacks,
                                settingsAccent = settingsAccent,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .zIndex(2f - absOffset * 0.65f)
                                    .graphicsLayer {
                                        cameraDistance = 16f * density
                                        rotationY = cardRotationY
                                        scaleX = cardScale
                                        scaleY = cardScale
                                        translationX = if (allowMotion) {
                                            signedOffset * -24.dp.toPx()
                                        } else {
                                            0f
                                        }
                                        alpha = cardAlpha
                                    }
                                    .clickable(enabled = page != currentIndex) {
                                        haptics.tick()
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    }
                            )
                        }
                    }

                    if (isCompactHeight) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center
                        ) {
                            carouselBlock(
                                Modifier
                                    .fillMaxWidth()
                                    .height(cardHeight)
                                    .padding(vertical = 6.dp),
                                cardWidth,
                                (cardHeight - 12.dp).coerceAtLeast(260.dp)
                            )
                        }
                    } else {
                        carouselBlock(
                            Modifier
                                .fillMaxSize()
                                .padding(top = 8.dp, bottom = 8.dp),
                            cardWidth,
                            cardHeight - 16.dp
                        )
                    }
                }

                // Bottom metadata, position indicator, Probar toggle & Original reset
                NowPlayingCarouselFooter(
                    style = currentStyle,
                    currentIndex = currentIndex,
                    totalCount = styles.size,
                    isApplied = isCurrentlyApplied,
                    interactiveMode = interactiveMode,
                    canResetToDefault = !isDefaultActive,
                    settingsAccent = settingsAccent,
                    haptics = haptics,
                    onToggleInteractive = {
                        haptics.tick()
                        interactiveMode = !interactiveMode
                    },
                    onPrevious = {
                        if (currentIndex > 0) {
                            haptics.tick()
                            scope.launch { pagerState.animateScrollToPage(currentIndex - 1) }
                        }
                    },
                    onNext = {
                        if (currentIndex < styles.lastIndex) {
                            haptics.tick()
                            scope.launch { pagerState.animateScrollToPage(currentIndex + 1) }
                        }
                    },
                    onResetToDefault = {
                        haptics.impact()
                        onResetToDefault()
                        val defaultIdx = styles.indexOf(NowPlayingStyle.DEFAULT).coerceAtLeast(0)
                        scope.launch { pagerState.animateScrollToPage(defaultIdx) }
                    }
                )
            }
        }
    }
}

@Composable
private fun NowPlayingCarouselCard(
    style: NowPlayingStyle,
    isActive: Boolean,
    isCurrentPage: Boolean,
    renderFullStage: Boolean,
    interactiveMode: Boolean,
    cardWidth: Dp,
    cardHeight: Dp,
    previewPlaybackState: PlaybackUiState,
    previewProgressFlow: StateFlow<PlaybackProgress>,
    isFavorite: Boolean,
    activeDynamic: DynamicArtworkPalette,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    callbacks: NowPlayingRenderCallbacks,
    settingsAccent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val cardShape = RoundedCornerShape(26.dp)

    // Virtual full-phone dimensions scaled proportionally to match the exact card frame so every
    // NowPlayingStyleStage layout preserves crisp typography, cover framing, and button spacing.
    val targetVirtualWidth = 380f
    val targetVirtualHeight = 720f
    val safeCardW = cardWidth.value.coerceAtLeast(160f)
    val safeCardH = cardHeight.value.coerceAtLeast(240f)
    val fitScale = minOf(safeCardW / targetVirtualWidth, safeCardH / targetVirtualHeight)
        .coerceIn(0.36f, 1.0f)
    val virtualWidth = (safeCardW / fitScale).dp
    val virtualHeight = (safeCardH / fitScale).dp

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.backgroundTop.copy(alpha = 0.96f),
                        palette.backgroundMid.copy(alpha = 0.98f),
                        palette.backgroundBottom
                    )
                )
            )
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) settingsAccent else Color.White.copy(alpha = if (palette.isDark) 0.18f else 0.30f),
                shape = cardShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (renderFullStage) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .requiredSize(width = virtualWidth, height = virtualHeight)
                        .graphicsLayer {
                            scaleX = fitScale
                            scaleY = fitScale
                        }
                ) {
                    NowPlayingStyleStage(
                        style = style,
                        playbackState = previewPlaybackState,
                        progressFlow = previewProgressFlow,
                        isFavorite = isFavorite,
                        activeDynamic = activeDynamic,
                        dynPrimary = activeDynamic.primary,
                        dynSecondary = activeDynamic.secondary,
                        dynAccent = activeDynamic.accent,
                        dynContrast = activeDynamic.contrast,
                        dynTitleTint = palette.textPrimary,
                        audiobookSpeed = audiobookSpeed,
                        replayGainEnabled = replayGainEnabled,
                        swipeDirection = 1,
                        callbacks = callbacks,
                        topBarContent = { immersiveOverlay ->
                            PreviewNowPlayingHeaderBar(
                                immersiveOverlay = immersiveOverlay,
                                indicatorColor = activeDynamic.secondary
                            )
                        }
                    )
                }
            }

            // When browsing the carousel (default), block NowPlayingStyleStage's internal swipe
            // listener without consuming events so horizontal drags bubble smoothly to HorizontalPager.
            if (!interactiveMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    awaitPointerEvent()
                                }
                            }
                        }
                )
            }
        } else {
            // Lightweight vector preview for off-center peeking cards so only active pages render fully
            NowPlayingStyleMiniature(
                style = style,
                accentColor = settingsAccent,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Discreet top status chips (design badge + active indicator)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = style.badge.uppercase(Locale.getDefault()),
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 3.5.dp)
            )

            if (isActive) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(settingsAccent)
                        .padding(horizontal = 8.dp, vertical = 3.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Diseño activo",
                        tint = Color(0xFF0B0A07),
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "EN USO",
                        color = Color(0xFF0B0A07),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Subtle interactive hint while testing controls on the active card
        if (interactiveMode && isCurrentPage) {
            Text(
                text = "Modo prueba activo · Pulsa «Deslizar» para cambiar",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp, start = 12.dp, end = 12.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.68f))
                    .border(1.dp, settingsAccent.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun NowPlayingCarouselFooter(
    style: NowPlayingStyle,
    currentIndex: Int,
    totalCount: Int,
    isApplied: Boolean,
    interactiveMode: Boolean,
    canResetToDefault: Boolean,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onToggleInteractive: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onResetToDefault: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val navBg = if (palette.isDark) Color.White.copy(alpha = 0.08f) else palette.glassSurface
    val navBorder = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder
    val toggleBg by animateColorAsState(
        targetValue = if (interactiveMode) settingsAccent.copy(alpha = 0.22f) else navBg,
        animationSpec = tween(durationMillis = 180),
        label = "np_interactive_bg"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (isApplied) "En uso actualmente · ${style.subtitle}" else style.subtitle,
            color = if (isApplied) settingsAccent else palette.textSecondary,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        // Row 1: Dot indicator with compact prev/next chevrons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(navBg)
                    .border(1.dp, navBorder, CircleShape)
                    .clickable(enabled = currentIndex > 0, onClick = onPrevious),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Anterior",
                    tint = if (currentIndex > 0) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }

            CarouselDotIndicator(
                currentIndex = currentIndex,
                totalCount = totalCount,
                accentColor = settingsAccent,
                inactiveColor = if (palette.isDark) Color.White.copy(alpha = 0.24f) else palette.textMuted.copy(alpha = 0.30f)
            )

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(navBg)
                    .border(1.dp, navBorder, CircleShape)
                    .clickable(enabled = currentIndex < totalCount - 1, onClick = onNext),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Siguiente",
                    tint = if (currentIndex < totalCount - 1) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Row 2: Position counter + Probar/Deslizar toggle + optional "Original" restore button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${currentIndex + 1} / $totalCount",
                color = palette.textPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(navBg)
                    .border(1.dp, navBorder, CircleShape)
                    .padding(horizontal = 11.dp, vertical = 5.dp)
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(toggleBg)
                    .border(
                        1.dp,
                        if (interactiveMode) settingsAccent.copy(alpha = 0.65f) else navBorder,
                        CircleShape
                    )
                    .clickable(onClick = onToggleInteractive)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (interactiveMode) Icons.Rounded.Swipe else Icons.Rounded.TouchApp,
                    contentDescription = null,
                    tint = if (interactiveMode) settingsAccent else palette.textPrimary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (interactiveMode) "Deslizar" else "Probar",
                    color = palette.textPrimary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }

            if (canResetToDefault) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(navBg)
                        .border(1.dp, navBorder, CircleShape)
                        .clickable { onResetToDefault() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = "Restaurar diseño original",
                        tint = settingsAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Original",
                        color = palette.textPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
internal fun NowPlayingStyleMiniature(
    style: NowPlayingStyle,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val goldLight = AureoGoldLight
    val goldRich = AureoGoldRich
    val silverAccent = AureoPalette.Silver
    val softGold = AureoGoldSoftText

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF14120F), Color(0xFF0B0A09), Color(0xFF171410))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f

            // Shared subtle Nautilus ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(goldRich.copy(alpha = 0.24f), silverAccent.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(cx, h * 0.34f),
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = Offset(cx, h * 0.34f)
            )

            // Header bar indicator
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(cx - w * 0.10f, h * 0.08f),
                size = Size(w * 0.20f, 2.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )

            when (style) {
                NowPlayingStyle.CLASSIC_AUREO -> {
                    val artSide = w * 0.62f
                    val artTop = h * 0.14f
                    val artLeft = cx - artSide / 2f
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            listOf(goldRich.copy(alpha = 0.72f), Color(0xFF242019), softGold.copy(alpha = 0.50f))
                        ),
                        topLeft = Offset(artLeft, artTop),
                        size = Size(artSide, artSide),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                    drawRoundRect(
                        color = goldLight.copy(alpha = 0.75f),
                        topLeft = Offset(artLeft, artTop),
                        size = Size(artSide, artSide),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    // Title & seekbar
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.80f),
                        topLeft = Offset(cx - w * 0.28f, h * 0.55f),
                        size = Size(w * 0.56f, 5.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.18f),
                        topLeft = Offset(w * 0.14f, h * 0.63f),
                        size = Size(w * 0.72f, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(goldRich, goldLight)),
                        topLeft = Offset(w * 0.14f, h * 0.63f),
                        size = Size(w * 0.40f, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = Offset(w * 0.54f, h * 0.63f + 2.dp.toPx())
                    )
                }

                NowPlayingStyle.VINYL_NEEDLE -> {
                    val discCenter = Offset(cx - w * 0.03f, h * 0.34f)
                    val discR = w * 0.30f
                    drawCircle(
                        color = Color(0xFF0A0C10),
                        radius = discR,
                        center = discCenter
                    )
                    for (rFactor in listOf(0.88f, 0.74f, 0.60f)) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.12f),
                            radius = discR * rFactor,
                            center = discCenter,
                            style = Stroke(width = 0.8.dp.toPx())
                        )
                    }
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(silverAccent.copy(alpha = 0.7f), goldLight, goldRich, silverAccent.copy(alpha = 0.7f)), center = discCenter),
                        radius = discR,
                        center = discCenter,
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                    drawCircle(
                        brush = Brush.linearGradient(listOf(goldLight, goldRich)),
                        radius = discR * 0.45f,
                        center = discCenter
                    )
                    // Tonearm pivot + needle
                    val pivot = Offset(w * 0.82f, h * 0.17f)
                    val tip = Offset(discCenter.x + discR * 0.55f, discCenter.y + discR * 0.18f)
                    drawLine(
                        brush = Brush.linearGradient(listOf(Color(0xFFE4E7EC), goldLight), start = pivot, end = tip),
                        start = pivot,
                        end = tip,
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = goldLight, radius = 5.dp.toPx(), center = pivot)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.78f),
                        topLeft = Offset(cx - w * 0.25f, h * 0.57f),
                        size = Size(w * 0.50f, 5.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(goldRich, goldLight)),
                        topLeft = Offset(w * 0.14f, h * 0.64f),
                        size = Size(w * 0.42f, 3.5.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }

                NowPlayingStyle.IMMERSIVE_FULL_COVER -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                goldRich.copy(alpha = 0.78f),
                                Color(0xFF332920),
                                Color(0xFF0B1117).copy(alpha = 0.96f),
                                Color(0xFF0B1117)
                            )
                        ),
                        topLeft = Offset.Zero,
                        size = Size(w, h * 0.70f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(goldLight.copy(alpha = 0.48f), Color.Transparent),
                            center = Offset(cx, h * 0.28f),
                            radius = w * 0.36f
                        ),
                        radius = w * 0.36f,
                        center = Offset(cx, h * 0.28f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.85f),
                        topLeft = Offset(cx - w * 0.28f, h * 0.55f),
                        size = Size(w * 0.56f, 5.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.18f),
                        topLeft = Offset(w * 0.14f, h * 0.62f),
                        size = Size(w * 0.72f, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF7B907D), goldLight)),
                        topLeft = Offset(w * 0.14f, h * 0.62f),
                        size = Size(w * 0.38f, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }

                NowPlayingStyle.WAVE_SPECTRUM_AUREO -> {
                    val artSide = w * 0.46f
                    val artLeft = cx - artSide / 2f
                    val artTop = h * 0.14f
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(goldRich.copy(alpha = 0.65f), Color(0xFF201D17))),
                        topLeft = Offset(artLeft, artTop),
                        size = Size(artSide, artSide),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                    drawRoundRect(
                        color = goldLight.copy(alpha = 0.62f),
                        topLeft = Offset(artLeft, artTop),
                        size = Size(artSide, artSide),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    // Deterministic miniature golden waveform bars
                    val barCount = 24
                    val waveLeft = w * 0.12f
                    val waveW = w * 0.76f
                    val step = waveW / barCount
                    val waveCy = h * 0.59f
                    for (i in 0 until barCount) {
                        val norm = i.toFloat() / (barCount - 1)
                        val amp = 0.32f + 0.68f * abs(sin(norm * PI * 2.5)).toFloat()
                        val halfH = amp * 13.dp.toPx()
                        val bx = waveLeft + (i + 0.5f) * step
                        val played = norm <= 0.52f
                        drawLine(
                            color = if (played) lerp(goldRich, goldLight, norm * 1.9f) else silverAccent.copy(alpha = 0.32f),
                            start = Offset(bx, waveCy - halfH),
                            end = Offset(bx, waveCy + halfH),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    drawCircle(
                        color = Color.White,
                        radius = 3.5.dp.toPx(),
                        center = Offset(waveLeft + waveW * 0.52f, waveCy)
                    )
                }

                NowPlayingStyle.FLOATING_GLASS_CARD -> {
                    val cardPadX = w * 0.10f
                    val cardTop = h * 0.13f
                    val cardW = w * 0.80f
                    val cardH = h * 0.58f
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.10f),
                        topLeft = Offset(cardPadX, cardTop),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            listOf(goldLight.copy(alpha = 0.60f), Color.White.copy(alpha = 0.25f), goldRich.copy(alpha = 0.45f))
                        ),
                        topLeft = Offset(cardPadX, cardTop),
                        size = Size(cardW, cardH),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    val artSide = cardW * 0.62f
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(goldRich.copy(alpha = 0.72f), Color(0xFF211C15))),
                        topLeft = Offset(cx - artSide / 2f, cardTop + 10.dp.toPx()),
                        size = Size(artSide, artSide),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.76f),
                        topLeft = Offset(cx - w * 0.22f, cardTop + artSide + 18.dp.toPx()),
                        size = Size(w * 0.44f, 4.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(goldRich, goldLight)),
                        topLeft = Offset(cardPadX + 12.dp.toPx(), cardTop + artSide + 28.dp.toPx()),
                        size = Size((cardW - 24.dp.toPx()) * 0.56f, 3.5.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }

                NowPlayingStyle.CIRCULAR_AUREO_RING -> {
                    val ringCenter = Offset(cx, h * 0.34f)
                    val ringR = w * 0.31f
                    val arcSize = Size(ringR * 2f, ringR * 2f)
                    val arcTopLeft = Offset(ringCenter.x - ringR, ringCenter.y - ringR)

                    drawArc(
                        color = silverAccent.copy(alpha = 0.28f),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    val playedSweep = 165f
                    drawArc(
                        brush = Brush.sweepGradient(listOf(goldRich, goldLight, goldRich), center = ringCenter),
                        startAngle = 135f,
                        sweepAngle = playedSweep,
                        useCenter = false,
                        topLeft = arcTopLeft,
                        size = arcSize,
                        style = Stroke(width = 3.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    val thumbAngle = (135f + playedSweep) * PI / 180.0
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = Offset(
                            ringCenter.x + (ringR * cos(thumbAngle)).toFloat(),
                            ringCenter.y + (ringR * sin(thumbAngle)).toFloat()
                        )
                    )
                    drawCircle(
                        brush = Brush.linearGradient(listOf(goldRich.copy(alpha = 0.72f), Color(0xFF211C15))),
                        radius = ringR * 0.72f,
                        center = ringCenter
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.80f),
                        topLeft = Offset(cx - w * 0.26f, h * 0.60f),
                        size = Size(w * 0.52f, 5.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
            }

            // Shared bottom mini transport silhouette (Play gold orb + flanking dots)
            val controlsY = h * 0.74f
            drawCircle(color = softGold.copy(alpha = 0.72f), radius = 3.dp.toPx(), center = Offset(cx - w * 0.26f, controlsY))
            drawCircle(color = Color.White.copy(alpha = 0.55f), radius = 3.dp.toPx(), center = Offset(cx - w * 0.14f, controlsY))
            drawCircle(
                brush = Brush.verticalGradient(listOf(goldLight, goldRich)),
                radius = 9.5.dp.toPx(),
                center = Offset(cx, controlsY)
            )
            drawCircle(color = Color.White.copy(alpha = 0.55f), radius = 3.dp.toPx(), center = Offset(cx + w * 0.14f, controlsY))
            drawCircle(color = accentColor.copy(alpha = 0.65f), radius = 3.dp.toPx(), center = Offset(cx + w * 0.26f, controlsY))
        }
    }
}

@Composable
private fun PreviewNowPlayingHeaderBar(
    immersiveOverlay: Boolean,
    indicatorColor: Color
) {
    val palette = LocalLumaPalette.current
    val iconTint = if (immersiveOverlay) Color.White else palette.textPrimary
    val labelTint = if (immersiveOverlay) Color.White.copy(alpha = 0.84f) else palette.textSecondary

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier
                .padding(8.dp)
                .size(26.dp)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(indicatorColor.copy(alpha = 0.50f))
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Reproduciendo ahora",
                color = labelTint,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Lyrics,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .padding(6.dp)
                    .size(20.dp)
            )
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .padding(6.dp)
                    .size(20.dp)
            )
        }
    }
}
