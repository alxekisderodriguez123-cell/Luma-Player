package com.xanderai.lumaplayer.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Scale
import com.xanderai.lumaplayer.data.model.CustomBackgroundType
import com.xanderai.lumaplayer.data.model.PresetBackgroundCategory
import com.xanderai.lumaplayer.data.model.PresetBackgroundItem
import com.xanderai.lumaplayer.data.model.PresetBackgrounds
import com.xanderai.lumaplayer.ui.components.LoopingMutedVideoBackground
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette

@Composable
internal fun BackgroundGalleryDialog(
    activePresetId: String,
    hasCustomFileBackground: Boolean,
    backgroundBlur: Float,
    backgroundDim: Float,
    backgroundBrightness: Float,
    initialPreviewId: String? = null,
    onApplyPreset: (String) -> Unit,
    onResetToDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val settingsAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary

    val initialItem = remember(initialPreviewId) { PresetBackgrounds.findById(initialPreviewId) }
    var selectedCategory by remember(initialItem) {
        mutableStateOf(initialItem?.category ?: PresetBackgroundCategory.STATIC)
    }
    var previewItem by remember(initialItem) { mutableStateOf(initialItem) }

    val visibleItems = remember(selectedCategory) {
        if (selectedCategory == PresetBackgroundCategory.STATIC) {
            PresetBackgrounds.staticItems
        } else {
            PresetBackgrounds.animatedItems
        }
    }

    val isDefaultActive = !hasCustomFileBackground && activePresetId == PresetBackgrounds.DEFAULT_ID

    Dialog(
        onDismissRequest = {
            if (previewItem != null) {
                previewItem = null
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
            if (previewItem != null) {
                val item = previewItem!!
                val isCurrentlyApplied = !hasCustomFileBackground && activePresetId == item.id
                BackgroundPreviewOverlay(
                    item = item,
                    isApplied = isCurrentlyApplied,
                    backgroundBlur = backgroundBlur,
                    backgroundDim = backgroundDim,
                    backgroundBrightness = backgroundBrightness,
                    settingsAccent = settingsAccent,
                    haptics = haptics,
                    onBack = { previewItem = null },
                    onApply = {
                        haptics.impact()
                        onApplyPreset(item.id)
                        previewItem = null
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    BackgroundGalleryHeader(
                        canResetToDefault = !isDefaultActive,
                        settingsAccent = settingsAccent,
                        haptics = haptics,
                        onBack = onDismiss,
                        onResetToDefault = onResetToDefault
                    )

                    if (hasCustomFileBackground) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(settingsAccent.copy(alpha = 0.12f))
                                .border(1.dp, settingsAccent.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Tienes un fondo propio activo. Elegir uno aquí lo reemplazará.",
                                color = palette.textPrimary,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    BackgroundCategoryPillBar(
                        selectedCategory = selectedCategory,
                        settingsAccent = settingsAccent,
                        haptics = haptics,
                        onSelectCategory = { selectedCategory = it }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = visibleItems,
                            key = { it.id }
                        ) { item ->
                            val isActive = !hasCustomFileBackground && activePresetId == item.id
                            BackgroundThumbnailCard(
                                item = item,
                                isActive = isActive,
                                settingsAccent = settingsAccent,
                                onClick = {
                                    haptics.tick()
                                    previewItem = item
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
private fun BackgroundGalleryHeader(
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
                text = "Galería de fondos",
                color = palette.textPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${PresetBackgrounds.staticItems.size} estáticos · ${PresetBackgrounds.animatedItems.size} animados",
                color = palette.textSecondary,
                fontSize = 12.sp,
                maxLines = 1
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
private fun BackgroundCategoryPillBar(
    selectedCategory: PresetBackgroundCategory,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onSelectCategory: (PresetBackgroundCategory) -> Unit
) {
    val palette = LocalLumaPalette.current
    val pillBg = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.56f)
    val pillBorder = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(CircleShape)
            .background(pillBg)
            .border(1.dp, pillBorder, CircleShape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val options = remember {
            listOf(
                PresetBackgroundCategory.STATIC to "Estáticos (${PresetBackgrounds.staticItems.size})",
                PresetBackgroundCategory.ANIMATED to "Animados (${PresetBackgrounds.animatedItems.size})"
            )
        }
        options.forEach { (category, label) ->
            val selected = selectedCategory == category
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            if (palette.isDark) Color(0xFF173A3B).copy(alpha = 0.92f)
                            else palette.accentPrimary.copy(alpha = 0.14f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .then(
                        if (selected) Modifier.border(1.2.dp, settingsAccent.copy(alpha = 0.85f), CircleShape)
                        else Modifier
                    )
                    .clickable {
                        haptics.tick()
                        onSelectCategory(category)
                    }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) palette.textPrimary else palette.textSecondary,
                    fontSize = 12.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun BackgroundThumbnailCard(
    item: PresetBackgroundItem,
    isActive: Boolean,
    settingsAccent: Color,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current
    val shape = RoundedCornerShape(18.dp)
    val imageRequest = remember(context, item.thumbnailResId) {
        ImageRequest.Builder(context)
            .data(item.thumbnailResId)
            .scale(Scale.FILL)
            .allowRgb565(true)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.62f)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.35f))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) settingsAccent else Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.25f),
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = imageRequest,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Top badges (discreet)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                item.category == PresetBackgroundCategory.ANIMATED -> {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = settingsAccent,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "ANIMADO",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        )
                    }
                }
                item.isDefault -> {
                    Text(
                        text = "ORIGINAL",
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.60f))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                else -> Spacer(modifier = Modifier.width(1.dp))
            }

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
                        contentDescription = "Fondo activo",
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
                            Color.Black.copy(alpha = 0.88f)
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 9.dp)
        ) {
            Text(
                text = item.title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isActive) "En uso actualmente" else item.subtitle,
                color = if (isActive) settingsAccent else Color.White.copy(alpha = 0.74f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BackgroundPreviewOverlay(
    item: PresetBackgroundItem,
    isApplied: Boolean,
    backgroundBlur: Float,
    backgroundDim: Float,
    backgroundBrightness: Float,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onBack: () -> Unit,
    onApply: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val effects = LocalLumaEffects.current
    var showInterfaceMock by remember { mutableStateOf(true) }

    val brightnessFilter = remember(backgroundBrightness) {
        ColorFilter.colorMatrix(
            ColorMatrix().apply {
                setToScale(backgroundBrightness, backgroundBrightness, backgroundBrightness, 1f)
            }
        )
    }
    val previewBlurModifier = if (showInterfaceMock && backgroundBlur > 0.02f && !effects.batterySaverMode) {
        Modifier.blur((backgroundBlur * 30f).dp)
    } else {
        Modifier
    }
    val dimAlpha = if (showInterfaceMock) backgroundDim.coerceIn(0.08f, 0.85f) else 0f

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Real wallpaper preview (live looping muted MP4 for animated, full-res JPG for static)
        if (item.mediaType == CustomBackgroundType.VIDEO && item.videoResId != null) {
            val rawUri = remember(context.packageName, item.videoResId) {
                PresetBackgrounds.buildRawResourceUri(context.packageName, item.videoResId)
            }
            LoopingMutedVideoBackground(
                videoUri = rawUri,
                shouldPlay = true,
                brightness = backgroundBrightness,
                lifecycleOwner = lifecycleOwner,
                modifier = Modifier
                    .fillMaxSize()
                    .then(previewBlurModifier)
            )
        } else if (item.imageResId != null) {
            val fullResRequest = remember(context, item.imageResId) {
                ImageRequest.Builder(context)
                    .data(item.imageResId)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = fullResRequest,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                colorFilter = brightnessFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .then(previewBlurModifier)
            )
        }

        if (dimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }

        // Discreet Aureo Player Liquid Glass mock overlay to preview legibility in context
        if (showInterfaceMock) {
            PreviewInterfaceMock(
                settingsAccent = settingsAccent,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(top = 64.dp, bottom = 104.dp, start = 18.dp, end = 18.dp)
            )
        }

        // Top controls bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.62f), Color.Transparent)
                    )
                )
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                haptics.tick()
                onBack()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver a la galería",
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (item.category == PresetBackgroundCategory.ANIMATED) {
                        "Vista previa animada en bucle"
                    } else {
                        "Vista previa estática"
                    },
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.5.sp
                )
            }
            Row(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .clickable {
                        haptics.tick()
                        showInterfaceMock = !showInterfaceMock
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (showInterfaceMock) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (showInterfaceMock) "Ver fondo" else "Ver interfaz",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Bottom discrete action strip
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.76f))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFF0E1B24).copy(alpha = 0.76f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable {
                            haptics.tick()
                            onBack()
                        }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Volver",
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1.3f)
                        .clip(CircleShape)
                        .background(
                            if (isApplied) Color.White.copy(alpha = 0.14f)
                            else settingsAccent
                        )
                        .clickable(enabled = !isApplied) { onApply() }
                        .padding(vertical = 11.dp),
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
                        text = if (isApplied) "Fondo aplicado" else "Aplicar fondo",
                        color = if (isApplied) Color.White else Color(0xFF06131B),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewInterfaceMock(
    settingsAccent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Aureo Player",
                color = Color.White.copy(alpha = 0.94f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            // Sample Liquid Glass card showing contrast & translucency
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF152933).copy(alpha = 0.36f))
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(settingsAccent.copy(alpha = 0.72f), Color(0xFF2B5B78).copy(alpha = 0.85f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reproducción actual",
                        color = settingsAccent,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Vista previa Liquid Glass",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Aureo Player",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Bottom mini-player + navigation bar silhouette
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF152933).copy(alpha = 0.42f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(settingsAccent.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tu biblioteca",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Cristal y legibilidad en vivo",
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 10.5.sp
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFF0A161E).copy(alpha = 0.56f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = settingsAccent, modifier = Modifier.size(18.dp))
                Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = Color.White.copy(alpha = 0.58f), modifier = Modifier.size(18.dp))
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = Color.White.copy(alpha = 0.58f), modifier = Modifier.size(18.dp))
                Icon(Icons.Rounded.QueueMusic, contentDescription = null, tint = Color.White.copy(alpha = 0.58f), modifier = Modifier.size(18.dp))
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White.copy(alpha = 0.58f), modifier = Modifier.size(18.dp))
            }
        }
    }
}
