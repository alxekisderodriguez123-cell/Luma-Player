package com.xanderai.lumaplayer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xanderai.lumaplayer.data.model.DynamicArtworkPalette
import com.xanderai.lumaplayer.data.model.NowPlayingStyle
import com.xanderai.lumaplayer.data.model.PlaybackProgress
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.data.model.RepeatMode
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import com.xanderai.lumaplayer.ui.theme.defaultDynamicPaletteFor
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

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
    val haptics = rememberLumaHaptics()
    val settingsAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary

    var previewStyle by remember(initialPreviewStyle) { mutableStateOf(initialPreviewStyle) }
    val isDefaultActive = activeStyle == NowPlayingStyle.DEFAULT

    Dialog(
        onDismissRequest = {
            if (previewStyle != null) {
                previewStyle = null
            } else {
                onDismiss()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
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
            val activePreview = previewStyle
            if (activePreview != null) {
                NowPlayingPreviewOverlay(
                    style = activePreview,
                    isApplied = activeStyle == activePreview,
                    sourcePlaybackState = playbackState,
                    sourceProgressFlow = progressFlow,
                    initialIsFavorite = isFavorite,
                    dynamicPalette = dynamicPalette,
                    audiobookSpeed = audiobookSpeed,
                    replayGainEnabled = replayGainEnabled,
                    settingsAccent = settingsAccent,
                    haptics = haptics,
                    onBack = { previewStyle = null },
                    onApply = {
                        haptics.impact()
                        onApplyStyle(activePreview)
                        previewStyle = null
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NowPlayingGalleryHeader(
                        canResetToDefault = !isDefaultActive,
                        settingsAccent = settingsAccent,
                        haptics = haptics,
                        onBack = onDismiss,
                        onResetToDefault = onResetToDefault
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = NowPlayingStyle.entries,
                            key = { it.id }
                        ) { style ->
                            val isActive = style == activeStyle
                            NowPlayingStyleGridCard(
                                style = style,
                                isActive = isActive,
                                settingsAccent = settingsAccent,
                                onClick = {
                                    haptics.tick()
                                    previewStyle = style
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingGalleryHeader(
    canResetToDefault: Boolean,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onBack: () -> Unit,
    onResetToDefault: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = {
            haptics.tick()
            onBack()
        }) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver",
                tint = palette.textPrimary
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Estilos de reproductor",
                color = palette.textPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${NowPlayingStyle.entries.size} diseños Now Playing · Toca uno para previsualizar",
                color = palette.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (canResetToDefault) {
            Row(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(CircleShape)
                    .background(if (palette.isDark) Color.White.copy(alpha = 0.08f) else palette.glassSurface)
                    .border(
                        1.dp,
                        if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder,
                        CircleShape
                    )
                    .clickable {
                        haptics.impact()
                        onResetToDefault()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = null,
                    tint = settingsAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Original",
                    color = palette.textPrimary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun NowPlayingStyleGridCard(
    style: NowPlayingStyle,
    isActive: Boolean,
    settingsAccent: Color,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.62f)
            .clip(shape)
            .background(Color(0xFF0B1117))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) settingsAccent else Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.25f),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        // Miniature architectural preview of the layout
        NowPlayingStyleMiniature(
            style = style,
            accentColor = settingsAccent,
            modifier = Modifier.fillMaxSize()
        )

        // Top badge + active checkmark matching BackgroundGalleryScreen
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = style.badge.uppercase(Locale.getDefault()),
                color = Color.White,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.60f))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            )

            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(settingsAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Diseño activo",
                        tint = Color(0xFF07131C),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Bottom caption scrim
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.72f),
                            Color.Black.copy(alpha = 0.90f)
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 9.dp)
        ) {
            Text(
                text = style.title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isActive) "En uso actualmente" else style.subtitle,
                color = if (isActive) settingsAccent else Color.White.copy(alpha = 0.74f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
    val cyan = AureoCyan
    val mint = AureoMint

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF101923), Color(0xFF0B1117), Color(0xFF131B24))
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
                    listOf(goldRich.copy(alpha = 0.22f), cyan.copy(alpha = 0.12f), Color.Transparent),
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
                            listOf(goldRich.copy(alpha = 0.72f), Color(0xFF23394D), cyan.copy(alpha = 0.55f))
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
                        brush = Brush.horizontalGradient(listOf(cyan, goldLight)),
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
                        brush = Brush.sweepGradient(listOf(cyan, goldLight, goldRich, cyan), center = discCenter),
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
                        brush = Brush.horizontalGradient(listOf(cyan, goldLight)),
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
                        brush = Brush.linearGradient(listOf(goldRich.copy(alpha = 0.65f), Color(0xFF203647))),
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
                            color = if (played) lerp(goldRich, goldLight, norm * 1.9f) else cyan.copy(alpha = 0.42f),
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
                        brush = Brush.linearGradient(listOf(goldRich.copy(alpha = 0.72f), Color(0xFF1F384A))),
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
                        brush = Brush.horizontalGradient(listOf(cyan, goldLight)),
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
                        color = cyan.copy(alpha = 0.42f),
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
                        brush = Brush.linearGradient(listOf(goldRich.copy(alpha = 0.72f), Color(0xFF1F384A))),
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
            drawCircle(color = mint.copy(alpha = 0.68f), radius = 3.dp.toPx(), center = Offset(cx - w * 0.26f, controlsY))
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
private fun NowPlayingPreviewOverlay(
    style: NowPlayingStyle,
    isApplied: Boolean,
    sourcePlaybackState: PlaybackUiState,
    sourceProgressFlow: StateFlow<PlaybackProgress>,
    initialIsFavorite: Boolean,
    dynamicPalette: DynamicArtworkPalette?,
    audiobookSpeed: Float,
    replayGainEnabled: Boolean,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onBack: () -> Unit,
    onApply: () -> Unit
) {
    BackHandler(onBack = onBack)

    val palette = LocalLumaPalette.current
    val sourceProgress by sourceProgressFlow.collectAsState()
    val hasActiveTrack = sourcePlaybackState.currentMediaId != null && sourcePlaybackState.currentTitle.isNotBlank()

    // Interactive local preview state so users can test Play/Pause/Seek/Shuffle/Favorite
    // without touching or interrupting real Media3 playback.
    var previewPlaying by remember(style, sourcePlaybackState.currentMediaId) {
        mutableStateOf(if (hasActiveTrack) sourcePlaybackState.isPlaying else true)
    }
    var previewShuffle by remember(style) {
        mutableStateOf(sourcePlaybackState.shuffleEnabled)
    }
    var previewRepeat by remember(style) {
        mutableStateOf(sourcePlaybackState.repeatMode)
    }
    var previewVolume by remember(style) {
        mutableFloatStateOf(if (hasActiveTrack) sourcePlaybackState.volume else 0.85f)
    }
    var previewFavorite by remember(style) {
        mutableStateOf(initialIsFavorite)
    }

    val previewDurationMs = remember(hasActiveTrack, sourcePlaybackState.durationMs, sourceProgress.durationMs) {
        if (hasActiveTrack) {
            sourceProgress.durationMs.takeIf { it > 0L } ?: sourcePlaybackState.durationMs.takeIf { it > 0L } ?: 202_000L
        } else {
            202_000L
        }
    }
    val initialPreviewPosMs = remember(hasActiveTrack, sourceProgress.positionMs, previewDurationMs) {
        if (hasActiveTrack) sourceProgress.positionMs.coerceIn(0L, previewDurationMs) else 79_000L
    }
    val previewProgressFlow = remember(style, sourcePlaybackState.currentMediaId) {
        MutableStateFlow(PlaybackProgress(positionMs = initialPreviewPosMs, durationMs = previewDurationMs))
    }

    val previewPlaybackState = remember(
        hasActiveTrack,
        sourcePlaybackState,
        previewPlaying,
        previewShuffle,
        previewRepeat,
        previewVolume,
        previewDurationMs
    ) {
        if (hasActiveTrack) {
            sourcePlaybackState.copy(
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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top preview navigation bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    haptics.tick()
                    onBack()
                }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver a los diseños",
                        tint = palette.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = style.title,
                        color = palette.textPrimary,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Previsualización en vivo · ${style.badge}",
                        color = palette.textSecondary,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Live scaled-to-fit showcase frame displaying the real Now Playing layout
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 460.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    palette.backgroundTop.copy(alpha = 0.94f),
                                    palette.backgroundMid.copy(alpha = 0.96f),
                                    palette.backgroundBottom.copy(alpha = 0.98f)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
                ) {
                    NowPlayingStyleStage(
                        style = style,
                        playbackState = previewPlaybackState,
                        progressFlow = previewProgressFlow,
                        isFavorite = previewFavorite,
                        activeDynamic = activeDynamic,
                        dynPrimary = activeDynamic.primary,
                        dynSecondary = activeDynamic.secondary,
                        dynAccent = activeDynamic.accent,
                        dynContrast = activeDynamic.contrast,
                        dynTitleTint = palette.textPrimary,
                        audiobookSpeed = audiobookSpeed,
                        replayGainEnabled = replayGainEnabled,
                        swipeDirection = 1,
                        callbacks = previewCallbacks,
                        topBarContent = { immersiveOverlay ->
                            PreviewNowPlayingHeaderBar(
                                immersiveOverlay = immersiveOverlay,
                                indicatorColor = activeDynamic.secondary
                            )
                        }
                    )
                }
            }

            // Bottom floating Liquid Glass action strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0E1B24).copy(alpha = 0.84f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable {
                                haptics.tick()
                                onBack()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Volver",
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 44.dp)
                            .clip(CircleShape)
                            .background(
                                if (isApplied) Color.White.copy(alpha = 0.14f)
                                else settingsAccent
                            )
                            .clickable(enabled = !isApplied) { onApply() }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isApplied) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = settingsAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (isApplied) "Diseño aplicado" else "Aplicar diseño",
                            color = if (isApplied) Color.White else Color(0xFF06131B),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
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
