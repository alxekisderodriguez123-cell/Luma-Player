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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VideoSettings
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.data.model.GestureSensitivity
import com.xanderai.lumaplayer.data.model.LibraryViewStyle
import com.xanderai.lumaplayer.data.model.MediaPermissionState
import com.xanderai.lumaplayer.data.model.MotionIntensity
import com.xanderai.lumaplayer.data.model.QueueBehavior
import com.xanderai.lumaplayer.data.model.SleepTimerState
import com.xanderai.lumaplayer.data.preferences.AppSettings
import com.xanderai.lumaplayer.data.repository.MediaDeleteHelper
import com.xanderai.lumaplayer.data.repository.ScanSummary
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsMotionSection(
    settings: AppSettings,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    haptics: LumaHapticsController,
    onSetAnimationsEnabled: (Boolean) -> Unit,
    onSetLibraryViewStyle: (LibraryViewStyle) -> Unit,
    onSetCoverFlowPerspective: (Float) -> Unit,
    onSetCardScale: (Float) -> Unit,
    onSetTransitionSpeed: (Float) -> Unit,
    onSetVerticalStackEnabled: (Boolean) -> Unit,
    onSetVerticalStackPerspective: (Float) -> Unit,
    onSetVerticalStackCardScale: (Float) -> Unit,
    onSetVerticalStackOverlap: (Float) -> Unit,
    onSetVerticalStackSpeed: (Float) -> Unit,
    onSetVerticalStackMotionIntensity: (MotionIntensity) -> Unit,
    onSetPinchZoomEnabled: (Boolean) -> Unit,
    onSetDynamicColorsEnabled: (Boolean) -> Unit,
    onSetMotionIntensity: (MotionIntensity) -> Unit,
    onSetGestureSensitivity: (GestureSensitivity) -> Unit,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetGestureHapticsEnabled: (Boolean) -> Unit,
    onSetVideoEffectsEnabled: (Boolean) -> Unit,
    onSetArtworkAnimationEnabled: (Boolean) -> Unit,
    onSetDynamicBackgroundEnabled: (Boolean) -> Unit,
    onSetLightingEffectsEnabled: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetBatterySaverMode: (Boolean) -> Unit,
    includeDynamicBackgroundToggle: Boolean = true
) {
    val highlightMotion = highlightedTargetKey == "sec_motion"

    SectionLabel("Movimiento, 3D y gestos")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_motion"))
            .settingsSectionHighlight(highlightMotion, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        SettingsToggleRow(
            icon = Icons.Rounded.AutoAwesome,
            title = "Animaciones globales",
            subtitle = "Transiciones suaves entre pantallas, barras y controles",
            checked = settings.animationsEnabled,
            onCheckedChange = {
                haptics.tick()
                onSetAnimationsEnabled(it)
            }
        )

        SettingsLibraryViewStyleBlock(
            libraryViewStyle = settings.libraryViewStyle,
            coverFlowPerspective = settings.coverFlowPerspective,
            cardScale = settings.cardScale,
            transitionSpeed = settings.transitionSpeed,
            haptics = haptics,
            onSetLibraryViewStyle = onSetLibraryViewStyle,
            onSetCoverFlowPerspective = onSetCoverFlowPerspective,
            onSetCardScale = onSetCardScale,
            onSetTransitionSpeed = onSetTransitionSpeed
        )

        SettingsToggleRow(
            icon = Icons.Rounded.Layers,
            title = "Carrusel vertical 3D",
            subtitle = "Tarjetas apiladas y superpuestas con perspectiva 3D e inercia natural",
            checked = settings.verticalStackEnabled,
            onCheckedChange = {
                haptics.tick()
                onSetVerticalStackEnabled(it)
            }
        )

        if (settings.verticalStackEnabled) {
            SettingsVerticalStackBlock(
                settings = settings,
                sectionAccent = sectionAccent,
                haptics = haptics,
                onSetVerticalStackPerspective = onSetVerticalStackPerspective,
                onSetVerticalStackCardScale = onSetVerticalStackCardScale,
                onSetVerticalStackOverlap = onSetVerticalStackOverlap,
                onSetVerticalStackSpeed = onSetVerticalStackSpeed,
                onSetVerticalStackMotionIntensity = onSetVerticalStackMotionIntensity
            )
        }

        SettingsMotionSelectorsBlock(
            pinchZoomEnabled = settings.pinchZoomEnabled,
            dynamicColorsEnabled = settings.dynamicColorsEnabled,
            motionIntensity = settings.motionIntensity,
            gestureSensitivity = settings.gestureSensitivity,
            haptics = haptics,
            onSetPinchZoomEnabled = onSetPinchZoomEnabled,
            onSetDynamicColorsEnabled = onSetDynamicColorsEnabled,
            onSetMotionIntensity = onSetMotionIntensity,
            onSetGestureSensitivity = onSetGestureSensitivity
        )

        SettingsMotionTogglesBlock(
            settings = settings,
            haptics = haptics,
            onSetHapticsEnabled = onSetHapticsEnabled,
            onSetGestureHapticsEnabled = onSetGestureHapticsEnabled,
            onSetVideoEffectsEnabled = onSetVideoEffectsEnabled,
            onSetArtworkAnimationEnabled = onSetArtworkAnimationEnabled,
            onSetDynamicBackgroundEnabled = onSetDynamicBackgroundEnabled,
            onSetLightingEffectsEnabled = onSetLightingEffectsEnabled,
            onSetReducedMotion = onSetReducedMotion,
            onSetBatterySaverMode = onSetBatterySaverMode,
            includeDynamicBackgroundToggle = includeDynamicBackgroundToggle
        )
    }
}

@Composable
private fun SettingsLibraryViewStyleBlock(
    libraryViewStyle: LibraryViewStyle,
    coverFlowPerspective: Float,
    cardScale: Float,
    transitionSpeed: Float,
    haptics: LumaHapticsController,
    onSetLibraryViewStyle: (LibraryViewStyle) -> Unit,
    onSetCoverFlowPerspective: (Float) -> Unit,
    onSetCardScale: (Float) -> Unit,
    onSetTransitionSpeed: (Float) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.ViewCarousel, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Estilo de visualización en bibliotecas",
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        SegmentedChoiceRow(
            options = listOf(
                LibraryViewStyle.COVER_FLOW to "Cover Flow",
                LibraryViewStyle.VERTICAL_WHEEL to "Rueda 3D",
                LibraryViewStyle.TRADITIONAL to "Tradicional"
            ),
            selected = libraryViewStyle,
            onSelect = { style ->
                haptics.tick()
                onSetLibraryViewStyle(style)
            }
        )
        Text(
            text = libraryViewStyle.subtitle,
            color = palette.textMuted,
            fontSize = 11.sp
        )
    }

    if (libraryViewStyle != LibraryViewStyle.TRADITIONAL) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            SettingsSliderRow(
                label = if (libraryViewStyle == LibraryViewStyle.VERTICAL_WHEEL) {
                    "Profundidad 3D Rueda Vertical"
                } else {
                    "Profundidad 3D Cover Flow"
                },
                valueLabel = "${(coverFlowPerspective * 100).toInt()}%",
                value = coverFlowPerspective,
                valueRange = 0.25f..1.4f,
                onValueChange = onSetCoverFlowPerspective
            )
            SettingsSliderRow(
                label = "Tamaño de tarjetas",
                valueLabel = "${(cardScale * 100).toInt()}%",
                value = cardScale,
                valueRange = 0.85f..1.2f,
                onValueChange = onSetCardScale
            )
        }
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        SettingsSliderRow(
            label = "Velocidad de transiciones",
            valueLabel = "${String.format("%.1f", transitionSpeed)}×",
            value = transitionSpeed,
            valueRange = 0.55f..1.50f,
            onValueChange = onSetTransitionSpeed
        )
    }
}

@Composable
private fun SettingsVerticalStackBlock(
    settings: AppSettings,
    sectionAccent: Color,
    haptics: LumaHapticsController,
    onSetVerticalStackPerspective: (Float) -> Unit,
    onSetVerticalStackCardScale: (Float) -> Unit,
    onSetVerticalStackOverlap: (Float) -> Unit,
    onSetVerticalStackSpeed: (Float) -> Unit,
    onSetVerticalStackMotionIntensity: (MotionIntensity) -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, top = 4.dp, bottom = 8.dp)
            .border(
                width = 1.dp,
                color = sectionAccent.copy(alpha = 0.24f),
                shape = RoundedCornerShape(14.dp)
            )
            .background(
                color = if (palette.isDark) Color.White.copy(alpha = 0.035f) else Color.White.copy(alpha = 0.42f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SettingsSliderRow(
            label = "Intensidad de profundidad y perspectiva",
            valueLabel = "${(settings.verticalStackPerspective * 100).toInt()}%",
            value = settings.verticalStackPerspective,
            valueRange = 0.25f..1.45f,
            onValueChange = onSetVerticalStackPerspective
        )
        SettingsSliderRow(
            label = "Escala de las tarjetas",
            valueLabel = "${(settings.verticalStackCardScale * 100).toInt()}%",
            value = settings.verticalStackCardScale,
            valueRange = 0.85f..1.20f,
            onValueChange = onSetVerticalStackCardScale
        )
        SettingsSliderRow(
            label = "Grado de superposición",
            valueLabel = "${(settings.verticalStackOverlap * 100).toInt()}%",
            value = settings.verticalStackOverlap,
            valueRange = 0f..0.75f,
            onValueChange = onSetVerticalStackOverlap
        )
        SettingsSliderRow(
            label = "Velocidad de animaciones",
            valueLabel = "${String.format("%.1f", settings.verticalStackSpeed)}×",
            value = settings.verticalStackSpeed,
            valueRange = 0.55f..1.50f,
            onValueChange = onSetVerticalStackSpeed
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Intensidad del movimiento",
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            SegmentedChoiceRow(
                options = MotionIntensity.entries.map { it to it.label },
                selected = settings.verticalStackMotionIntensity,
                onSelect = {
                    haptics.tick()
                    onSetVerticalStackMotionIntensity(it)
                }
            )
        }
    }
}

@Composable
private fun SettingsMotionSelectorsBlock(
    pinchZoomEnabled: Boolean,
    dynamicColorsEnabled: Boolean,
    motionIntensity: MotionIntensity,
    gestureSensitivity: GestureSensitivity,
    haptics: LumaHapticsController,
    onSetPinchZoomEnabled: (Boolean) -> Unit,
    onSetDynamicColorsEnabled: (Boolean) -> Unit,
    onSetMotionIntensity: (MotionIntensity) -> Unit,
    onSetGestureSensitivity: (GestureSensitivity) -> Unit
) {
    val palette = LocalLumaPalette.current
    SettingsToggleRow(
        icon = Icons.Rounded.ZoomIn,
        title = "Zoom dinámico con dos dedos",
        subtitle = "Pellizca para ajustar densidad y tamaño con transición progresiva",
        checked = pinchZoomEnabled,
        onCheckedChange = {
            haptics.tick()
            onSetPinchZoomEnabled(it)
        }
    )
    SettingsToggleRow(
        icon = Icons.Rounded.ColorLens,
        title = "Colores dinámicos de carátula",
        subtitle = "Adapta botones y resaltado a los colores del álbum",
        checked = dynamicColorsEnabled,
        onCheckedChange = {
            haptics.tick()
            onSetDynamicColorsEnabled(it)
        }
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Intensidad de efectos de movimiento",
            color = palette.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        SegmentedChoiceRow(
            options = MotionIntensity.entries.map { it to it.label },
            selected = motionIntensity,
            onSelect = {
                haptics.tick()
                onSetMotionIntensity(it)
            }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Swipe, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sensibilidad de gestos al deslizar",
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        SegmentedChoiceRow(
            options = GestureSensitivity.entries.map { it to it.label },
            selected = gestureSensitivity,
            onSelect = {
                haptics.tick()
                onSetGestureSensitivity(it)
            }
        )
    }
}

@Composable
private fun SettingsMotionTogglesBlock(
    settings: AppSettings,
    haptics: LumaHapticsController,
    onSetHapticsEnabled: (Boolean) -> Unit,
    onSetGestureHapticsEnabled: (Boolean) -> Unit,
    onSetVideoEffectsEnabled: (Boolean) -> Unit,
    onSetArtworkAnimationEnabled: (Boolean) -> Unit,
    onSetDynamicBackgroundEnabled: (Boolean) -> Unit,
    onSetLightingEffectsEnabled: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetBatterySaverMode: (Boolean) -> Unit,
    includeDynamicBackgroundToggle: Boolean = true
) {
    SettingsToggleRow(
        icon = Icons.Rounded.Vibration,
        title = "Efectos hápticos generales",
        subtitle = "Respuesta táctil en botones, pestañas, favoritos y cola",
        checked = settings.hapticsEnabled,
        onCheckedChange = {
            onSetHapticsEnabled(it)
            if (it) haptics.impact()
        }
    )
    SettingsToggleRow(
        icon = Icons.Rounded.TouchApp,
        title = "Háptica en gestos y reordenamiento",
        subtitle = "Vibración sutil al cambiar pista, abrir letra o arrastrar elementos",
        checked = settings.gestureHapticsEnabled,
        onCheckedChange = {
            onSetGestureHapticsEnabled(it)
            if (it) haptics.tick()
        }
    )
    SettingsToggleRow(
        icon = Icons.Rounded.VideoSettings,
        title = "Gestos táctiles en reproductor de vídeo",
        subtitle = "Doble toque ±10s, brillo izquierdo, volumen derecho y barrido",
        checked = settings.videoEffectsEnabled,
        onCheckedChange = {
            haptics.tick()
            onSetVideoEffectsEnabled(it)
        }
    )
    SettingsToggleRow(
        icon = Icons.Rounded.Image,
        title = "Animación de portadas",
        subtitle = "Desplazamiento direccional, halo y respiración al reproducir",
        checked = settings.artworkAnimationEnabled,
        onCheckedChange = {
            haptics.tick()
            onSetArtworkAnimationEnabled(it)
        }
    )
    if (includeDynamicBackgroundToggle) {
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
    SettingsToggleRow(
        icon = Icons.Rounded.LightMode,
        title = "Reflejos e iluminación cristal",
        subtitle = "Bordes especulares y sombras ambientales en tarjetas",
        checked = settings.lightingEffectsEnabled,
        onCheckedChange = {
            haptics.tick()
            onSetLightingEffectsEnabled(it)
        }
    )
    SettingsToggleRow(
        icon = Icons.Rounded.AccessibilityNew,
        title = "Modo movimiento reducido",
        subtitle = "Minimiza desplazamientos y prioriza desvanecimientos rápidos",
        checked = settings.reducedMotion,
        onCheckedChange = {
            haptics.tick()
            onSetReducedMotion(it)
        }
    )
    SettingsToggleRow(
        icon = Icons.Rounded.BatterySaver,
        title = "Modo ahorro de batería",
        subtitle = "Reduce el desenfoque en vivo, animaciones 3D y efectos ambientales",
        checked = settings.batterySaverMode,
        onCheckedChange = {
            haptics.tick()
            onSetBatterySaverMode(it)
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsPlaybackSection(
    settings: AppSettings,
    sleepTimer: SleepTimerState,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    haptics: LumaHapticsController,
    onSetLyricsAutoScrollEnabled: (Boolean) -> Unit,
    onSetLyricsKaraokeEnabled: (Boolean) -> Unit,
    onSetLyricsFontScale: (Float) -> Unit,
    onSetCrossfadeSeconds: (Int) -> Unit,
    onSetGaplessPlayback: (Boolean) -> Unit,
    onSetResumePlayback: (Boolean) -> Unit,
    onSetBackgroundPlayback: (Boolean) -> Unit,
    onSetContinueVideoAudioInBackground: (Boolean) -> Unit,
    onOpenTimerDialog: () -> Unit,
    onOpenQueueBehaviorDialog: () -> Unit
) {
    val highlightPlayback = highlightedTargetKey == "sec_playback"
    val highlightVideoAudio = highlightedTargetKey == "row_continue_video_audio"

    SectionLabel("Reproducción y Letras")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_playback"))
            .settingsSectionHighlight(highlightPlayback, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        SettingsToggleRow(
            icon = Icons.Rounded.Sync,
            title = "Desplazamiento automático en letras",
            subtitle = "Sigue automáticamente el verso actual durante toda la canción",
            checked = settings.lyricsAutoScrollEnabled,
            onCheckedChange = {
                haptics.tick()
                onSetLyricsAutoScrollEnabled(it)
            }
        )
        SettingsToggleRow(
            icon = Icons.Rounded.Lyrics,
            title = "Resaltado karaoke por palabra",
            subtitle = "Anima palabra por palabra cuando el archivo LRC incluye marcas",
            checked = settings.lyricsKaraokeEnabled,
            onCheckedChange = {
                haptics.tick()
                onSetLyricsKaraokeEnabled(it)
            }
        )
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            SettingsSliderRow(
                label = "Tamaño de texto en letras",
                valueLabel = "${(settings.lyricsFontScale * 100).toInt()}%",
                value = settings.lyricsFontScale,
                valueRange = 0.8f..1.4f,
                onValueChange = onSetLyricsFontScale
            )
        }
        Column(modifier = Modifier.padding(vertical = 10.dp)) {
            SettingsSliderRow(
                label = "Crossfade entre pistas",
                valueLabel = if (settings.crossfadeSeconds == 0) "Desactivado" else "${settings.crossfadeSeconds} s",
                value = settings.crossfadeSeconds.toFloat(),
                valueRange = 0f..12f,
                onValueChange = { onSetCrossfadeSeconds(it.toInt()) }
            )
        }
        SettingsToggleRow(
            icon = Icons.Rounded.PlayCircle,
            title = "Reproducción sin pausas (Gapless)",
            checked = settings.gaplessPlayback,
            onCheckedChange = onSetGaplessPlayback
        )
        SettingsToggleRow(
            icon = Icons.Rounded.Refresh,
            title = "Reanudar última sesión al abrir",
            checked = settings.resumePlaybackOnStart,
            onCheckedChange = onSetResumePlayback
        )
        SettingsToggleRow(
            icon = Icons.Rounded.Headphones,
            title = "Reproducción en segundo plano",
            checked = settings.backgroundPlayback,
            onCheckedChange = onSetBackgroundPlayback
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(requesterFor("row_continue_video_audio"))
                .settingsSectionHighlight(highlightVideoAudio, sectionAccent, 14.dp)
        ) {
            SettingsToggleRow(
                icon = Icons.Rounded.Movie,
                title = "Seguir solo audio al salir del vídeo",
                subtitle = "Al volver atrás desde un vídeo, continúa escuchándose en segundo plano",
                checked = settings.continueVideoAudioInBackground,
                onCheckedChange = {
                    haptics.tick()
                    onSetContinueVideoAudioInBackground(it)
                }
            )
        }
        SettingsNavRow(
            icon = Icons.Rounded.Timer,
            title = "Temporizador de apagado",
            valueText = if (sleepTimer.active) "${(sleepTimer.remainingSeconds / 60) + 1} min" else "Desactivado",
            onClick = onOpenTimerDialog
        )
        SettingsNavRow(
            icon = Icons.Rounded.QueueMusic,
            title = "Comportamiento de la cola",
            valueText = if (settings.queueBehavior == QueueBehavior.REPLACE_WITH_LIST) "Lista" else "Individual",
            onClick = onOpenQueueBehaviorDialog
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsLibrarySection(
    autoScanOnStart: Boolean,
    permissionState: MediaPermissionState,
    scanSummary: ScanSummary,
    duplicatesCount: Int,
    excludedPathsCount: Int,
    canManageMediaDirectly: Boolean,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    onSetAutoScan: (Boolean) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onScanNow: () -> Unit,
    onOpenDuplicatesDialog: () -> Unit,
    onOpenExcludedDialog: () -> Unit,
    onClearArtworkCache: () -> Unit,
    onOpenManageMediaSettings: () -> Unit
) {
    val highlightLibrary = highlightedTargetKey == "sec_library"

    SectionLabel("Biblioteca")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_library"))
            .settingsSectionHighlight(highlightLibrary, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        SettingsToggleRow(
            icon = Icons.Rounded.Refresh,
            title = "Escaneo automático al iniciar",
            checked = autoScanOnStart,
            onCheckedChange = onSetAutoScan
        )
        SettingsNavRow(
            icon = Icons.Rounded.LockOpen,
            title = "Permisos multimedia",
            valueText = when {
                permissionState.hasAllAccess -> "Concedidos"
                permissionState.hasAnyAccess -> "Acceso parcial"
                else -> "Denegados"
            },
            onClick = {
                if (permissionState.hasAllAccess || permissionState.permanentlyDenied) {
                    onOpenAppSettings()
                } else {
                    onRequestPermission()
                }
            }
        )
        SettingsNavRow(
            icon = Icons.Rounded.FindInPage,
            title = "Escanear biblioteca ahora",
            valueText = "${scanSummary.totalAudio} pistas · ${scanSummary.totalVideos} vídeos",
            onClick = onScanNow
        )
        SettingsNavRow(
            icon = Icons.Rounded.Info,
            title = "Archivos duplicados",
            valueText = "$duplicatesCount grupos",
            onClick = onOpenDuplicatesDialog
        )
        SettingsNavRow(
            icon = Icons.Rounded.FolderOff,
            title = "Carpetas excluidas",
            valueText = "$excludedPathsCount",
            onClick = onOpenExcludedDialog
        )
        SettingsNavRow(
            icon = Icons.Rounded.Image,
            title = "Limpiar caché de portadas ID3",
            valueText = "Recargar",
            onClick = onClearArtworkCache
        )
        if (MediaDeleteHelper.canOfferManageMediaSetting()) {
            SettingsNavRow(
                icon = Icons.Rounded.AdminPanelSettings,
                title = "Gestión multimedia directa",
                valueText = if (canManageMediaDirectly) "Concedida" else "Opcional",
                onClick = onOpenManageMediaSettings
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsAudioSection(
    settings: AppSettings,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    haptics: LumaHapticsController,
    onOpenEqualizer: () -> Unit,
    onSetReplayGainEnabled: (Boolean) -> Unit,
    onSetReplayGainPreampDb: (Float) -> Unit,
    onSetAudiobookModeEnabled: (Boolean) -> Unit,
    onSetAudiobookSpeed: (Float) -> Unit,
    onOpenShuffleBlacklist: () -> Unit
) {
    val highlightAudio = highlightedTargetKey == "sec_audio"

    SectionLabel("Audio")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_audio"))
            .settingsSectionHighlight(highlightAudio, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        SettingsNavRow(
            icon = Icons.Rounded.Equalizer,
            title = "Ecualizador y efectos 3D",
            valueText = "10 bandas",
            onClick = onOpenEqualizer
        )
        SettingsToggleRow(
            icon = Icons.Rounded.Headphones,
            title = "ReplayGain (normalización)",
            subtitle = "Ajusta el volumen según la etiqueta real del archivo sin modificarlo",
            checked = settings.replayGainEnabled,
            onCheckedChange = {
                haptics.tick()
                onSetReplayGainEnabled(it)
            }
        )
        if (settings.replayGainEnabled) {
            Box(modifier = Modifier.padding(vertical = 4.dp)) {
                SettingsSliderRow(
                    label = "Preamplificación ReplayGain",
                    valueLabel = String.format(Locale.US, "%+.1f dB", settings.replayGainPreampDb),
                    value = settings.replayGainPreampDb,
                    valueRange = -6f..6f,
                    onValueChange = { onSetReplayGainPreampDb(it) }
                )
            }
        }
        SettingsToggleRow(
            icon = Icons.Rounded.Bookmark,
            title = "Modo audiolibro y grabaciones",
            subtitle = "Saltos ±15/30 s, marcadores y reanudación automática de posición",
            checked = settings.audiobookModeEnabled,
            onCheckedChange = {
                haptics.tick()
                onSetAudiobookModeEnabled(it)
            }
        )
        if (settings.audiobookModeEnabled) {
            Box(modifier = Modifier.padding(vertical = 4.dp)) {
                SettingsSliderRow(
                    label = "Velocidad de audiolibro",
                    valueLabel = String.format(Locale.US, "%.2f×", settings.audiobookSpeed),
                    value = settings.audiobookSpeed,
                    valueRange = 0.5f..2.5f,
                    onValueChange = { onSetAudiobookSpeed(it) }
                )
            }
        }
        SettingsNavRow(
            icon = Icons.Rounded.Shuffle,
            title = "Modo aleatorio y exclusiones",
            valueText = settings.shuffleMode.label,
            onClick = onOpenShuffleBlacklist
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsHomeLayoutSection(
    enabledQuickActionsCount: Int,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    onOpenHomeLayoutCustomizer: () -> Unit,
    onOpenQuickActionsCustomizer: () -> Unit
) {
    val highlight = highlightedTargetKey == "sec_home_layout"
    SectionLabel("Pantalla de inicio")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_home_layout"))
            .settingsSectionHighlight(highlight, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        SettingsNavRow(
            icon = Icons.Rounded.Tune,
            title = "Distribución de Inicio",
            valueText = "Ordenar",
            onClick = onOpenHomeLayoutCustomizer
        )
        SettingsNavRow(
            icon = Icons.Rounded.Tune,
            title = "Acciones rápidas de Inicio",
            valueText = "$enabledQuickActionsCount activas",
            onClick = onOpenQuickActionsCustomizer
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsLibraryToolsSection(
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    onOpenTags: () -> Unit,
    onOpenSmartPlaylists: () -> Unit,
    onOpenStats: () -> Unit
) {
    val highlight = highlightedTargetKey == "sec_library_tools"
    SectionLabel("Organización y estadísticas")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_library_tools"))
            .settingsSectionHighlight(highlight, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        SettingsNavRow(
            icon = Icons.Rounded.Label,
            title = "Etiquetas personalizadas",
            valueText = "Gestionar",
            onClick = onOpenTags
        )
        SettingsNavRow(
            icon = Icons.Rounded.AutoAwesome,
            title = "Listas inteligentes",
            valueText = "Reglas",
            onClick = onOpenSmartPlaylists
        )
        SettingsNavRow(
            icon = Icons.Rounded.BarChart,
            title = "Estadísticas personales",
            valueText = "Ver",
            onClick = onOpenStats
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsGeneralSection(
    notificationsEnabled: Boolean,
    musicalPromptsEnabled: Boolean,
    weeklyRecapEnabled: Boolean,
    notificationsPermissionGranted: Boolean,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    haptics: LumaHapticsController,
    onSetNotifications: (Boolean) -> Unit,
    onSetMusicalPrompts: (Boolean) -> Unit,
    onSetWeeklyRecap: (Boolean) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenAboutDialog: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val highlightGeneral = highlightedTargetKey == "sec_general"

    SectionLabel("General y Acerca de")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_general"))
            .settingsSectionHighlight(highlightGeneral, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        SettingsToggleRow(
            icon = Icons.Rounded.Notifications,
            title = "Notificaciones de Aureo Player",
            subtitle = "Controles multimedia y avisos cuando se añaden nuevas canciones o vídeos",
            checked = notificationsEnabled,
            onCheckedChange = onSetNotifications
        )
        SettingsToggleRow(
            icon = Icons.Rounded.Notifications,
            title = "Sugerencias musicales locales",
            subtitle = "Recordatorios ocasionales para volver a escuchar tu biblioteca (máx. 1 cada 48h)",
            checked = musicalPromptsEnabled,
            onCheckedChange = onSetMusicalPrompts
        )
        SettingsToggleRow(
            icon = Icons.Rounded.Notifications,
            title = "Resumen semanal local",
            subtitle = "Canciones y artistas más escuchados según tu actividad real en el dispositivo",
            checked = weeklyRecapEnabled,
            onCheckedChange = onSetWeeklyRecap
        )
        if (!notificationsPermissionGranted) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accentPrimary.copy(alpha = 0.14f))
                    .border(1.dp, palette.accentSecondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .clickable {
                        haptics.impact()
                        onRequestNotificationPermission()
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = palette.accentSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Permiso de notificaciones de Android pendiente",
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Toca aquí para permitir que Aureo Player envíe notificaciones",
                        color = palette.textSecondary,
                        fontSize = 11.sp
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = palette.accentSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        SettingsNavRow(
            icon = Icons.Rounded.Language,
            title = "Idioma de la interfaz",
            valueText = "Español",
            onClick = {}
        )
        SettingsNavRow(
            icon = Icons.Rounded.Info,
            title = "Acerca de Aureo Player",
            valueText = "v1.0.0",
            onClick = onOpenAboutDialog
        )
    }
}
