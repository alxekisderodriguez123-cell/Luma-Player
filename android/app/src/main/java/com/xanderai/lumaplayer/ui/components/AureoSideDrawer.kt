package com.xanderai.lumaplayer.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaEffects
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette

enum class AureoDrawerAction {
    THEMES,
    WIDGETS,
    EQUALIZER,
    NOW_PLAYING,
    SLEEP_TIMER,
    PLAYLISTS,
    MP4_TO_MP3,
    SETTINGS
}

private data class DrawerMenuEntry(
    val action: AureoDrawerAction,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val highlighted: Boolean = false
)

private val PRIMARY_DRAWER_ENTRIES = listOf(
    DrawerMenuEntry(
        action = AureoDrawerAction.THEMES,
        title = "Temas",
        subtitle = "Fondos estáticos y animados",
        icon = Icons.Rounded.Checkroom
    ),
    DrawerMenuEntry(
        action = AureoDrawerAction.WIDGETS,
        title = "Widgets",
        subtitle = "Compacto, Mediano y Expandido",
        icon = Icons.Rounded.Widgets
    ),
    DrawerMenuEntry(
        action = AureoDrawerAction.EQUALIZER,
        title = "Ecualizador",
        subtitle = "Bandas, graves y virtualizador",
        icon = Icons.Rounded.GraphicEq
    ),
    DrawerMenuEntry(
        action = AureoDrawerAction.NOW_PLAYING,
        title = "Now Playing",
        subtitle = "Galería de estilos del reproductor",
        icon = Icons.Rounded.Album
    ),
    DrawerMenuEntry(
        action = AureoDrawerAction.SLEEP_TIMER,
        title = "Temporizador",
        subtitle = "Detener reproducción automáticamente",
        icon = Icons.Rounded.Timer
    ),
    DrawerMenuEntry(
        action = AureoDrawerAction.PLAYLISTS,
        title = "Playlists",
        subtitle = "Tus listas y colecciones locales",
        icon = Icons.Rounded.QueueMusic
    ),
    DrawerMenuEntry(
        action = AureoDrawerAction.MP4_TO_MP3,
        title = "MP4 a MP3",
        subtitle = "Convertir vídeo a audio real local",
        icon = Icons.Rounded.AudioFile,
        highlighted = true
    )
)

/**
 * ChatGPT-style lateral Gold Liquid Glass navigation drawer.
 * Keeps playback active, supports swipe-left dismissal, scrim tap, and back press.
 * Uses unified Material Rounded icons (no bundled SVG assets exist in this repository).
 */
@Composable
fun AureoSideDrawerOverlay(
    visible: Boolean,
    sleepTimerLabel: String? = null,
    onDismiss: () -> Unit,
    onSelectAction: (AureoDrawerAction) -> Unit
) {
    val palette = LocalLumaPalette.current
    val effects = LocalLumaEffects.current
    val haptics = rememberLumaHaptics()
    var dragOffsetX by remember { mutableFloatStateOf(0f) }

    if (visible) {
        BackHandler(enabled = true) { onDismiss() }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(effects.duration(220))),
        exit = fadeOut(tween(effects.duration(180))),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            val panelShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
            val panelBrush = remember(palette.isDark) {
                if (palette.isDark) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xF614120E),
                            Color(0xFA0C0B09),
                            Color(0xFC080807)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xF8FFFFFF),
                            Color(0xF8F4F0E7)
                        )
                    )
                }
            }
            val panelBorder = remember(palette.isDark) {
                Brush.linearGradient(
                    listOf(
                        AureoPalette.GoldLight.copy(alpha = if (palette.isDark) 0.58f else 0.72f),
                        AureoPalette.GoldRich.copy(alpha = if (palette.isDark) 0.28f else 0.40f),
                        Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.48f),
                        AureoPalette.GoldLight.copy(alpha = if (palette.isDark) 0.36f else 0.44f)
                    )
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .fillMaxWidth(0.82f)
                    .widthIn(max = 330.dp)
                    .animateEnterExit(
                        enter = slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { -it },
                        exit = slideOutHorizontally(
                            animationSpec = tween(effects.duration(220))
                        ) { -it }
                    )
                    .graphicsLayer {
                        translationX = dragOffsetX.coerceAtMost(0f)
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (dragOffsetX < -110f) {
                                    onDismiss()
                                }
                                dragOffsetX = 0f
                            },
                            onDragCancel = { dragOffsetX = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                dragOffsetX = (dragOffsetX + dragAmount).coerceAtMost(0f)
                            }
                        )
                    }
                    .shadow(
                        elevation = 24.dp,
                        shape = panelShape,
                        ambientColor = Color.Black,
                        spotColor = AureoPalette.GoldRich.copy(alpha = 0.28f)
                    )
                    .clip(panelShape)
                    .background(panelBrush)
                    .border(width = 1.2.dp, brush = panelBorder, shape = panelShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    // Drawer Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LumaLogoMark(size = 38.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Aureo Player",
                                color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "Menú principal",
                                color = palette.textMuted,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.tick()
                                onDismiss()
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (palette.isDark) Color.White.copy(alpha = 0.08f)
                                    else Color.Black.copy(alpha = 0.06f)
                                )
                                .border(
                                    0.9.dp,
                                    AureoPalette.GoldLight.copy(alpha = if (palette.isDark) 0.30f else 0.40f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cerrar menú",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(
                        color = AureoPalette.GoldRich.copy(alpha = if (palette.isDark) 0.24f else 0.30f),
                        thickness = 1.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Scrollable Menu Entries
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PRIMARY_DRAWER_ENTRIES.forEach { entry ->
                            val subtitleText = if (entry.action == AureoDrawerAction.SLEEP_TIMER && !sleepTimerLabel.isNullOrBlank()) {
                                "Activo · $sleepTimerLabel"
                            } else {
                                entry.subtitle
                            }
                            DrawerOptionRow(
                                entry = entry,
                                subtitle = subtitleText,
                                onClick = {
                                    haptics.tick()
                                    onDismiss()
                                    onSelectAction(entry.action)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(
                        color = AureoPalette.GoldRich.copy(alpha = if (palette.isDark) 0.22f else 0.28f),
                        thickness = 1.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Anchored Settings entry at the bottom (ChatGPT-style footer slot)
                    DrawerOptionRow(
                        entry = DrawerMenuEntry(
                            action = AureoDrawerAction.SETTINGS,
                            title = "Ajustes",
                            subtitle = "Apariencia, audio, copias y avisos",
                            icon = Icons.Rounded.Settings
                        ),
                        subtitle = "Apariencia, audio, copias y avisos",
                        onClick = {
                            haptics.tick()
                            onDismiss()
                            onSelectAction(AureoDrawerAction.SETTINGS)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerOptionRow(
    entry: DrawerMenuEntry,
    subtitle: String,
    onClick: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val shape = RoundedCornerShape(16.dp)
    val rowBg = when {
        entry.highlighted && palette.isDark -> AureoPalette.GoldRich.copy(alpha = 0.16f)
        entry.highlighted -> AureoPalette.GoldRich.copy(alpha = 0.14f)
        palette.isDark -> Color.White.copy(alpha = 0.05f)
        else -> Color.Black.copy(alpha = 0.04f)
    }
    val rowBorder = when {
        entry.highlighted -> AureoPalette.GoldLight.copy(alpha = if (palette.isDark) 0.52f else 0.65f)
        palette.isDark -> AureoPalette.GoldLight.copy(alpha = 0.16f)
        else -> palette.glassSubtleBorder.copy(alpha = 0.65f)
    }
    val iconTint = if (entry.highlighted || palette.isDark) AureoPalette.GoldLight else palette.accentPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(rowBg)
            .border(width = 1.dp, color = rowBorder, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (palette.isDark) AureoPalette.GoldRich.copy(alpha = 0.16f)
                    else palette.accentPrimary.copy(alpha = 0.12f)
                )
                .border(
                    width = 0.9.dp,
                    color = AureoPalette.GoldLight.copy(alpha = if (palette.isDark) 0.36f else 0.42f),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = entry.icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = palette.textSecondary.copy(alpha = 0.85f),
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = if (palette.isDark) AureoPalette.GoldSoft.copy(alpha = 0.72f) else palette.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}
