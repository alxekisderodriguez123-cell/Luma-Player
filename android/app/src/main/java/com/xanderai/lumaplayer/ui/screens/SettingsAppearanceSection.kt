package com.xanderai.lumaplayer.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.xanderai.lumaplayer.data.model.AccentPreset
import com.xanderai.lumaplayer.data.model.CustomBackgroundType
import com.xanderai.lumaplayer.data.model.LiquidGlassMode
import com.xanderai.lumaplayer.data.model.NowPlayingStyle
import com.xanderai.lumaplayer.data.model.PresetBackgroundCategory
import com.xanderai.lumaplayer.data.model.PresetBackgrounds
import com.xanderai.lumaplayer.data.model.ThemeMode
import com.xanderai.lumaplayer.data.preferences.AppSettings
import com.xanderai.lumaplayer.ui.components.LiquidGlassSlider
import com.xanderai.lumaplayer.ui.components.LiquidGlassSliderOrientation
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsThemeAndGlassSection(
    settings: AppSettings,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    subtleDividerColor: Color,
    pillContainerBg: Color,
    pillContainerBorder: Color,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetLiquidGlassMode: (LiquidGlassMode) -> Unit,
    onSetCardTransparency: (Float) -> Unit,
    onSetGlassBlurLevel: (Float) -> Unit,
    onSetGlassRefractionLevel: (Float) -> Unit = {},
    onSetGlassReflectionLevel: (Float) -> Unit = {},
    onSetGlassLightingLevel: (Float) -> Unit = {},
    onSetAccentPreset: (AccentPreset) -> Unit,
    onOpenNowPlayingGallery: (NowPlayingStyle?) -> Unit,
    onResetDefaultNowPlayingStyle: () -> Unit,
    onRestoreDefaultAppearance: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val highlightAppearance = highlightedTargetKey == "sec_appearance"
    val highlightNowPlaying = highlightedTargetKey == "row_now_playing_style"

    SectionLabel("Apariencia y cristal")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_appearance"))
            .settingsSectionHighlight(highlightAppearance, settingsAccent, 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsThemeSelectorRow(
            selectedTheme = settings.themeMode,
            pillContainerBg = pillContainerBg,
            pillContainerBorder = pillContainerBorder,
            haptics = haptics,
            onSetThemeMode = onSetThemeMode
        )

        SettingsLiquidGlassQualityBlock(
            liquidGlassMode = settings.liquidGlassMode,
            pillContainerBg = pillContainerBg,
            pillContainerBorder = pillContainerBorder,
            subtleDividerColor = subtleDividerColor,
            settingsAccent = settingsAccent,
            haptics = haptics,
            onSetLiquidGlassMode = onSetLiquidGlassMode
        )

        val opticalActive = settings.liquidGlassMode == LiquidGlassMode.FULL ||
            settings.liquidGlassMode == LiquidGlassMode.BALANCED
        val lightingActive = settings.liquidGlassMode != LiquidGlassMode.OFF &&
            settings.lightingEffectsEnabled
        val reflectionActive = opticalActive && settings.lightingEffectsEnabled
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            LiquidGlassSlider(
                value = settings.cardTransparency,
                valueRange = 0.15f..1f,
                onValueChange = onSetCardTransparency,
                orientation = LiquidGlassSliderOrientation.VERTICAL,
                label = "Opacidad",
                valueLabel = "${(settings.cardTransparency * 100).toInt()}%",
                icon = Icons.Rounded.Layers,
                verticalTrackHeight = 148.dp,
                modifier = Modifier.weight(1f)
            )
            LiquidGlassSlider(
                value = settings.glassBlurLevel,
                valueRange = 0f..1f,
                onValueChange = onSetGlassBlurLevel,
                orientation = LiquidGlassSliderOrientation.VERTICAL,
                label = "Desenfoque",
                valueLabel = if (opticalActive) "${(settings.glassBlurLevel * 100).toInt()}%" else "Inactivo",
                icon = Icons.Rounded.BlurOn,
                enabled = opticalActive,
                useRgbAccent = opticalActive,
                verticalTrackHeight = 148.dp,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            val refractionPct = (settings.glassRefractionLevel * 100).toInt()
            LiquidGlassSlider(
                value = settings.glassRefractionLevel,
                valueRange = 0f..1f,
                onValueChange = onSetGlassRefractionLevel,
                orientation = LiquidGlassSliderOrientation.VERTICAL,
                label = "Refracción",
                valueLabel = when {
                    !opticalActive -> "Inactivo"
                    refractionPct <= 0 -> "Apagada"
                    else -> "$refractionPct%"
                },
                icon = Icons.Rounded.AutoAwesome,
                enabled = opticalActive,
                useRgbAccent = opticalActive && refractionPct > 0,
                verticalTrackHeight = 134.dp,
                modifier = Modifier.weight(1f)
            )
            LiquidGlassSlider(
                value = settings.glassReflectionLevel,
                valueRange = 0f..1f,
                onValueChange = onSetGlassReflectionLevel,
                orientation = LiquidGlassSliderOrientation.VERTICAL,
                label = "Reflejos",
                valueLabel = if (reflectionActive) "${(settings.glassReflectionLevel * 100).toInt()}%" else "Inactivo",
                icon = Icons.Rounded.LightMode,
                enabled = reflectionActive,
                verticalTrackHeight = 134.dp,
                modifier = Modifier.weight(1f)
            )
            LiquidGlassSlider(
                value = settings.glassLightingLevel,
                valueRange = 0f..1f,
                onValueChange = onSetGlassLightingLevel,
                orientation = LiquidGlassSliderOrientation.VERTICAL,
                label = "Iluminación",
                valueLabel = if (lightingActive) "${(settings.glassLightingLevel * 100).toInt()}%" else "Inactivo",
                icon = Icons.Rounded.BrightnessHigh,
                enabled = lightingActive,
                verticalTrackHeight = 134.dp,
                modifier = Modifier.weight(1f)
            )
        }

        SettingsAccentColorsBlock(
            selectedPreset = settings.accentPreset,
            haptics = haptics,
            onSetAccentPreset = onSetAccentPreset
        )

        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(subtleDividerColor))

        SettingsNowPlayingStyleBlock(
            activeStyle = settings.nowPlayingStyle,
            highlight = highlightNowPlaying,
            bringIntoViewRequester = requesterFor("row_now_playing_style"),
            pillContainerBg = pillContainerBg,
            pillContainerBorder = pillContainerBorder,
            settingsAccent = settingsAccent,
            haptics = haptics,
            onOpenGallery = onOpenNowPlayingGallery,
            onResetDefault = onResetDefaultNowPlayingStyle
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(pillContainerBg)
                .border(1.dp, pillContainerBorder, CircleShape)
                .clickable {
                    haptics.impact()
                    onRestoreDefaultAppearance()
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.Restore, contentDescription = null, tint = settingsAccent, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Restaurar apariencia predeterminada",
                color = palette.textPrimary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsBackgroundsSection(
    settings: AppSettings,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    subtleDividerColor: Color,
    pillContainerBg: Color,
    pillContainerBorder: Color,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onOpenBackgroundGallery: (String?) -> Unit,
    onResetDefaultBackground: () -> Unit,
    onPickCustomBackgroundClick: () -> Unit,
    onRemoveCustomBackground: () -> Unit,
    onSetBackgroundBlur: (Float) -> Unit,
    onSetBackgroundDim: (Float) -> Unit,
    onSetBackgroundBrightness: (Float) -> Unit,
    onSetDynamicBackgroundEnabled: (Boolean) -> Unit
) {
    val highlightBackgrounds = highlightedTargetKey == "sec_backgrounds"
    val highlightBg = highlightedTargetKey == "row_custom_bg"

    SectionLabel("Fondos de pantalla")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_backgrounds"))
            .settingsSectionHighlight(highlightBackgrounds, settingsAccent, 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SettingsPresetBackgroundStrip(
            presetBackgroundId = settings.presetBackgroundId,
            hasCustomFile = settings.customBackgroundPath?.let { File(it).exists() } == true,
            pillContainerBg = pillContainerBg,
            pillContainerBorder = pillContainerBorder,
            settingsAccent = settingsAccent,
            haptics = haptics,
            onOpenGallery = onOpenBackgroundGallery,
            onResetDefault = onResetDefaultBackground
        )

        SettingsCustomBackgroundBlock(
            customBackgroundPath = settings.customBackgroundPath,
            customBackgroundType = settings.customBackgroundType,
            presetBackgroundId = settings.presetBackgroundId,
            highlightBg = highlightBg,
            bringIntoViewRequester = requesterFor("row_custom_bg"),
            pillContainerBg = pillContainerBg,
            pillContainerBorder = pillContainerBorder,
            settingsAccent = settingsAccent,
            haptics = haptics,
            onPickClick = onPickCustomBackgroundClick,
            onRemoveClick = onRemoveCustomBackground
        )

        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(subtleDividerColor))

        SettingsBackgroundSlidersBlock(
            backgroundBlur = settings.backgroundBlur,
            backgroundDim = settings.backgroundDim,
            backgroundBrightness = settings.backgroundBrightness,
            onSetBackgroundBlur = onSetBackgroundBlur,
            onSetBackgroundDim = onSetBackgroundDim,
            onSetBackgroundBrightness = onSetBackgroundBrightness
        )

        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(subtleDividerColor))

        SettingsToggleRow(
            icon = Icons.Rounded.Wallpaper,
            title = "Fondo dinámico ambiental",
            subtitle = "Adapta la iluminación de fondo según la carátula",
            checked = settings.dynamicBackgroundEnabled,
            onCheckedChange = {
                haptics.tick()
                onSetDynamicBackgroundEnabled(it)
            }
        )
    }
}

@Composable
private fun SettingsThemeSelectorRow(
    selectedTheme: ThemeMode,
    pillContainerBg: Color,
    pillContainerBorder: Color,
    haptics: LumaHapticsController,
    onSetThemeMode: (ThemeMode) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(
            text = "Tema de la aplicación",
            color = palette.textPrimary,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        val themeOptions = remember {
            listOf(
                ThemeMode.LIGHT to "Claro",
                ThemeMode.DARK to "Oscuro",
                ThemeMode.AUTO to "Auto"
            )
        }
        val activeBorderBrush = remember(palette.isDark, palette.accentPrimary, palette.accentSecondary) {
            if (palette.isDark) {
                Brush.horizontalGradient(
                    listOf(
                        AureoPalette.Cyan.copy(alpha = 0.92f),
                        AureoPalette.GoldLight.copy(alpha = 0.90f)
                    )
                )
            } else {
                Brush.horizontalGradient(
                    listOf(palette.accentPrimary, palette.accentSecondary)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(pillContainerBg)
                .border(1.dp, pillContainerBorder, CircleShape)
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            themeOptions.forEach { (mode, label) ->
                val selected = selectedTheme == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                if (palette.isDark) AureoPalette.ActivePillDark.copy(alpha = 0.92f)
                                else palette.accentPrimary.copy(alpha = 0.14f)
                            } else Color.Transparent
                        )
                        .then(
                            if (selected) Modifier.border(1.3.dp, activeBorderBrush, CircleShape)
                            else Modifier
                        )
                        .clickable {
                            haptics.tick()
                            onSetThemeMode(mode)
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) palette.textPrimary else palette.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsPresetBackgroundStrip(
    presetBackgroundId: String,
    hasCustomFile: Boolean,
    pillContainerBg: Color,
    pillContainerBorder: Color,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onOpenGallery: (String?) -> Unit,
    onResetDefault: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current
    val featuredItems = remember {
        listOfNotNull(
            PresetBackgrounds.findById(PresetBackgrounds.DEFAULT_ID),
            PresetBackgrounds.findById("ondas_espectrales"),
            PresetBackgrounds.findById("seda_cromatica"),
            PresetBackgrounds.findById("panal_dual")
        )
    }
    val canResetDefault = hasCustomFile || presetBackgroundId != PresetBackgrounds.DEFAULT_ID

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Fondo de pantalla",
                    color = palette.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${PresetBackgrounds.staticItems.size} estáticos · ${PresetBackgrounds.animatedItems.size} animados",
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(pillContainerBg)
                    .border(1.dp, pillContainerBorder, CircleShape)
                    .clickable {
                        haptics.tick()
                        onOpenGallery(null)
                    }
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Wallpaper,
                    contentDescription = null,
                    tint = settingsAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Galería",
                    color = settingsAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            featuredItems.forEach { item ->
                val isSelected = !hasCustomFile && presetBackgroundId == item.id
                val thumbReq = remember(context, item.thumbnailResId) {
                    ImageRequest.Builder(context)
                        .data(item.thumbnailResId)
                        .allowRgb565(true)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .crossfade(false)
                        .build()
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            haptics.tick()
                            onOpenGallery(item.id)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.76f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                            .border(
                                width = if (isSelected) 1.8.dp else 1.dp,
                                color = if (isSelected) settingsAccent else pillContainerBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        AsyncImage(
                            model = thumbReq,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (item.category == PresetBackgroundCategory.ANIMATED) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .padding(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = settingsAccent,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(settingsAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF0B0A07),
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = item.title,
                        color = if (isSelected) palette.textPrimary else palette.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (canResetDefault) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        haptics.tick()
                        onResetDefault()
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Volver a Eclipse Áureo (predeterminado)",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SettingsCustomBackgroundBlock(
    customBackgroundPath: String?,
    customBackgroundType: CustomBackgroundType,
    presetBackgroundId: String,
    highlightBg: Boolean,
    bringIntoViewRequester: BringIntoViewRequester,
    pillContainerBg: Color,
    pillContainerBorder: Color,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onPickClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current
    val activePreset = remember(presetBackgroundId) {
        PresetBackgrounds.findById(presetBackgroundId) ?: PresetBackgrounds.defaultItem
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester)
            .settingsSectionHighlight(highlightBg, settingsAccent, 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Fondo personalizado",
            color = palette.textPrimary,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val bgFile = customBackgroundPath?.let { File(it) }?.takeIf { it.exists() }
            val resolvedBgType = when {
                bgFile == null -> CustomBackgroundType.NONE
                customBackgroundType != CustomBackgroundType.NONE -> customBackgroundType
                bgFile.extension.equals("gif", ignoreCase = true) -> CustomBackgroundType.GIF
                bgFile.extension.lowercase() in setOf("mp4", "mkv", "webm", "mov", "m4v") -> CustomBackgroundType.VIDEO
                else -> CustomBackgroundType.IMAGE
            }
            val thumbModel = remember(context, bgFile, resolvedBgType, activePreset.thumbnailResId) {
                when {
                    bgFile == null -> ImageRequest.Builder(context)
                        .data(activePreset.thumbnailResId)
                        .allowRgb565(true)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .crossfade(false)
                        .build()
                    resolvedBgType == CustomBackgroundType.VIDEO -> ImageRequest.Builder(context)
                        .data(bgFile)
                        .videoFrameMillis(500)
                        .crossfade(false)
                        .build()
                    else -> bgFile
                }
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (palette.isDark) Color.White.copy(alpha = 0.06f) else palette.backgroundMid)
                    .border(1.dp, pillContainerBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = thumbModel,
                    contentDescription = "Fondo actual",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                val badgeText = when {
                    resolvedBgType == CustomBackgroundType.VIDEO -> "VÍDEO"
                    resolvedBgType == CustomBackgroundType.GIF -> "GIF"
                    bgFile == null && activePreset.category == PresetBackgroundCategory.ANIMATED -> "ANIM"
                    else -> null
                }
                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 3.dp, vertical = 1.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (resolvedBgType) {
                        CustomBackgroundType.IMAGE -> "Imagen propia activa"
                        CustomBackgroundType.GIF -> "GIF animado activo"
                        CustomBackgroundType.VIDEO -> "Vídeo propio en bucle"
                        CustomBackgroundType.NONE -> activePreset.title
                    },
                    color = palette.textPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (bgFile == null) {
                        if (activePreset.isDefault) "Predeterminado · Imagen, GIF o vídeo propio"
                        else "${activePreset.category.label} · Imagen, GIF o vídeo propio"
                    } else {
                        "Imagen, GIF o vídeo (máx. 15 MB)"
                    },
                    color = palette.textMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(pillContainerBg)
                    .border(1.dp, pillContainerBorder, CircleShape)
                    .clickable {
                        haptics.tick()
                        onPickClick()
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = settingsAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (bgFile != null) "Cambiar" else "Elegir",
                    color = settingsAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            if (bgFile != null) {
                IconButton(
                    onClick = {
                        haptics.impact()
                        onRemoveClick()
                    },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Quitar fondo propio",
                        tint = palette.danger,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsBackgroundSlidersBlock(
    backgroundBlur: Float,
    backgroundDim: Float,
    backgroundBrightness: Float,
    onSetBackgroundBlur: (Float) -> Unit,
    onSetBackgroundDim: (Float) -> Unit,
    onSetBackgroundBrightness: (Float) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Ajustes del fondo",
            color = palette.textPrimary,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            LiquidGlassSlider(
                value = backgroundBlur,
                valueRange = 0f..1f,
                onValueChange = onSetBackgroundBlur,
                orientation = LiquidGlassSliderOrientation.VERTICAL,
                label = "Desenfoque",
                valueLabel = "${(backgroundBlur * 100).toInt()}%",
                icon = Icons.Rounded.BlurOn,
                verticalTrackHeight = 154.dp,
                modifier = Modifier.weight(1f)
            )
            LiquidGlassSlider(
                value = backgroundDim,
                valueRange = 0.05f..0.85f,
                onValueChange = onSetBackgroundDim,
                orientation = LiquidGlassSliderOrientation.VERTICAL,
                label = "Oscurecimiento",
                valueLabel = "${(backgroundDim * 100).toInt()}%",
                icon = Icons.Rounded.Contrast,
                verticalTrackHeight = 154.dp,
                modifier = Modifier.weight(1f)
            )
            LiquidGlassSlider(
                value = backgroundBrightness,
                valueRange = 0.45f..1.3f,
                onValueChange = onSetBackgroundBrightness,
                orientation = LiquidGlassSliderOrientation.VERTICAL,
                label = "Brillo",
                valueLabel = "${(backgroundBrightness * 100).toInt()}%",
                icon = Icons.Rounded.BrightnessHigh,
                useRgbAccent = true,
                verticalTrackHeight = 154.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SettingsLiquidGlassQualityBlock(
    liquidGlassMode: LiquidGlassMode,
    pillContainerBg: Color,
    pillContainerBorder: Color,
    subtleDividerColor: Color,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onSetLiquidGlassMode: (LiquidGlassMode) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Calidad Liquid Glass",
            color = palette.textPrimary,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = liquidGlassMode.subtitle,
            color = palette.textMuted,
            fontSize = 11.5.sp
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(pillContainerBg)
                .border(1.dp, pillContainerBorder, CircleShape)
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val modes = LiquidGlassMode.entries
            modes.forEachIndexed { idx, mode ->
                val selected = liquidGlassMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(
                            if (selected) {
                                if (palette.isDark) AureoPalette.ActivePillDark.copy(alpha = 0.92f)
                                else palette.accentPrimary.copy(alpha = 0.14f)
                            } else Color.Transparent
                        )
                        .then(
                            if (selected) Modifier.border(1.2.dp, settingsAccent.copy(alpha = 0.85f), CircleShape)
                            else Modifier
                        )
                        .clickable {
                            haptics.tick()
                            onSetLiquidGlassMode(mode)
                        }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        color = if (selected) palette.textPrimary else palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (idx < modes.lastIndex && !selected && liquidGlassMode != modes[idx + 1]) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(14.dp)
                            .background(subtleDividerColor)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsAccentColorsBlock(
    selectedPreset: AccentPreset,
    haptics: LumaHapticsController,
    onSetAccentPreset: (AccentPreset) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Acento de color", color = palette.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AccentPreset.entries.forEach { preset ->
                val selected = selectedPreset == preset
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(preset.primaryHex))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable {
                            haptics.tick()
                            onSetAccentPreset(preset)
                        }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SettingsNowPlayingStyleBlock(
    activeStyle: NowPlayingStyle,
    highlight: Boolean,
    bringIntoViewRequester: BringIntoViewRequester,
    pillContainerBg: Color,
    pillContainerBorder: Color,
    settingsAccent: Color,
    haptics: LumaHapticsController,
    onOpenGallery: (NowPlayingStyle?) -> Unit,
    onResetDefault: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val previewStrip = remember {
        listOf(
            NowPlayingStyle.CLASSIC_AUREO,
            NowPlayingStyle.VINYL_NEEDLE,
            NowPlayingStyle.IMMERSIVE_FULL_COVER,
            NowPlayingStyle.CIRCULAR_AUREO_RING
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester)
            .settingsSectionHighlight(highlight, settingsAccent, 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Diseño de reproducción",
                    color = palette.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Actual: ${activeStyle.title} · ${NowPlayingStyle.entries.size} diseños disponibles",
                    color = palette.textMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(pillContainerBg)
                    .border(1.dp, pillContainerBorder, CircleShape)
                    .clickable {
                        haptics.tick()
                        onOpenGallery(null)
                    }
                    .padding(horizontal = 11.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = settingsAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Galería",
                    color = settingsAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            previewStrip.forEach { style ->
                val isSelected = activeStyle == style
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            haptics.tick()
                            onOpenGallery(style)
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.76f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0B1117))
                            .border(
                                width = if (isSelected) 1.8.dp else 1.dp,
                                color = if (isSelected) settingsAccent else pillContainerBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        NowPlayingStyleMiniature(
                            style = style,
                            accentColor = settingsAccent,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(settingsAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF0B0A07),
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = style.badge,
                        color = if (isSelected) palette.textPrimary else palette.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (activeStyle != NowPlayingStyle.DEFAULT) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        haptics.tick()
                        onResetDefault()
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Volver a Clásico Áureo (predeterminado)",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
