package com.xanderai.lumaplayer.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.data.model.PlaybackUiState
import com.xanderai.lumaplayer.ui.components.ArtworkThumbnail
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.aureoHeaderGlow
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import com.xanderai.lumaplayer.widget.LumaWidgetProvider
import com.xanderai.lumaplayer.widget.WidgetSizeBucket

private data class WidgetDimensionSpec(
    val bucket: WidgetSizeBucket,
    val title: String,
    val gridLabel: String,
    val description: String,
    val previewHeightDp: Int
)

private val WIDGET_DIMENSION_SPECS = listOf(
    WidgetDimensionSpec(
        bucket = WidgetSizeBucket.COMPACT,
        title = "Compacto",
        gridLabel = "4×1 · Desde 250×64 dp",
        description = "Barra horizontal minimalista con carátula, título y controles básicos.",
        previewHeightDp = 74
    ),
    WidgetDimensionSpec(
        bucket = WidgetSizeBucket.MEDIUM,
        title = "Mediano",
        gridLabel = "4×2 · Desde 250×96 dp",
        description = "Equilibrio ideal entre portada destacada, artista y controles multimedia.",
        previewHeightDp = 122
    ),
    WidgetDimensionSpec(
        bucket = WidgetSizeBucket.EXPANDED,
        title = "Expandido",
        gridLabel = "4×3 · Desde 250×168 dp",
        description = "Vista amplia inmersiva con portada grande y controles cómodos.",
        previewHeightDp = 178
    )
)

/**
 * Dedicated screen presenting the 3 existing real Aureo Player widget size buckets
 * (COMPACT, MEDIUM, EXPANDED) defined in LumaWidgetProvider / WidgetArtworkRenderer.
 */
@Composable
fun WidgetsPickerScreen(
    playbackState: PlaybackUiState,
    onBack: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val context = LocalContext.current
    var selectedBucket by remember { mutableStateOf(WidgetSizeBucket.MEDIUM) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    val selectedSpec = remember(selectedBucket) {
        WIDGET_DIMENSION_SPECS.first { it.bucket == selectedBucket }
    }

    val requestPinWidget: () -> Unit = {
        haptics.impact()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = AppWidgetManager.getInstance(context)
            val provider = ComponentName(context, LumaWidgetProvider::class.java)
            if (manager.isRequestPinAppWidgetSupported) {
                val ok = runCatching {
                    manager.requestPinAppWidget(provider, null, null)
                }.getOrDefault(false)
                feedbackMessage = if (ok) {
                    "Solicitud enviada al launcher. Después puedes ajustar el tamaño «${selectedSpec.title}» (${selectedSpec.gridLabel}) manteniendo pulsado el widget."
                } else {
                    "No se pudo abrir el diálogo automático. Añade el widget de Aureo Player desde la pantalla de inicio y redimensiónalo a ${selectedSpec.gridLabel}."
                }
            } else {
                feedbackMessage = "Tu launcher no admite fijar widgets automáticamente. Mantén pulsada la pantalla de inicio → Widgets → Aureo Player."
            }
        } else {
            feedbackMessage = "Mantén pulsada la pantalla de inicio → Widgets → Aureo Player."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .aureoHeaderGlow(heightDp = 220f, intensity = 0.90f)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    haptics.tick()
                    onBack()
                },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f))
                    .border(0.9.dp, AureoPalette.GoldLight.copy(alpha = 0.35f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = palette.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Widgets",
                    color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Los 3 tamaños existentes de Aureo Player",
                    color = palette.textMuted,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Rounded.Widgets,
                contentDescription = null,
                tint = AureoPalette.GoldLight,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "El mismo widget adaptable cambia automáticamente entre los diseños Compacto, Mediano y Expandido según el espacio en tu pantalla de inicio.",
                color = palette.textSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )

            WIDGET_DIMENSION_SPECS.forEach { spec ->
                val isSelected = spec.bucket == selectedBucket
                val borderColors = if (isSelected) {
                    listOf(AureoPalette.GoldLight, AureoPalette.GoldRich, AureoPalette.GoldLight)
                } else null

                LiquidGlassCard(
                    cornerRadius = 22.dp,
                    tier = LumaGlassTier.CARD,
                    strong = isSelected,
                    borderColors = borderColors,
                    onClick = {
                        haptics.tick()
                        selectedBucket = spec.bucket
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = spec.title,
                                    color = if (isSelected && palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = spec.gridLabel,
                                    color = AureoPalette.GoldSoft,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Seleccionado",
                                    tint = AureoPalette.GoldLight,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        WidgetDimensionPreview(
                            spec = spec,
                            playbackState = playbackState
                        )

                        Text(
                            text = spec.description,
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            if (feedbackMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AureoPalette.GoldRich.copy(alpha = 0.14f))
                        .border(1.dp, AureoPalette.GoldLight.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = feedbackMessage.orEmpty(),
                        color = palette.textPrimary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = requestPinWidget,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AureoPalette.GoldRich,
                    contentColor = Color(0xFF12100A)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddToHomeScreen,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Añadir widget (${selectedSpec.title})",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WidgetDimensionPreview(
    spec: WidgetDimensionSpec,
    playbackState: PlaybackUiState
) {
    val sampleTitle = playbackState.currentTitle.ifBlank { "Aureo Player" }
    val sampleSub = playbackState.currentSubtitle.ifBlank { "Listo para reproducir" }
    val shape = RoundedCornerShape(18.dp)
    val bgBrush = Brush.linearGradient(
        listOf(
            Color(0xFF1D1912),
            Color(0xFF0E0D0B),
            Color(0xFF1A1610)
        )
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(spec.previewHeightDp.dp)
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, AureoPalette.GoldLight.copy(alpha = 0.42f), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        when (spec.bucket) {
            WidgetSizeBucket.COMPACT -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PreviewArt(playbackState = playbackState, sizeDp = 46)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sampleTitle, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(sampleSub, color = AureoPalette.GoldSoft.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(alpha = 0.82f), modifier = Modifier.size(20.dp))
                    Icon(if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = AureoPalette.GoldLight, modifier = Modifier.size(24.dp))
                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(alpha = 0.82f), modifier = Modifier.size(20.dp))
                }
            }
            WidgetSizeBucket.MEDIUM -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PreviewArt(playbackState = playbackState, sizeDp = 82)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("AUREO PLAYER", color = AureoPalette.GoldLight, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(sampleTitle, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(sampleSub, color = Color.White.copy(alpha = 0.72f), fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(22.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(AureoPalette.GoldRich),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color(0xFF14110B), modifier = Modifier.size(20.dp))
                            }
                            Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
            WidgetSizeBucket.EXPANDED -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PreviewArt(playbackState = playbackState, sizeDp = 96)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("AUREO PLAYER · EXPANDIDO", color = AureoPalette.GoldLight, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(sampleTitle, color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(sampleSub, color = Color.White.copy(alpha = 0.74f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(alpha = 0.90f), modifier = Modifier.size(26.dp))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AureoPalette.GoldRich),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color(0xFF14110B), modifier = Modifier.size(26.dp))
                        }
                        Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(alpha = 0.90f), modifier = Modifier.size(26.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewArt(playbackState: PlaybackUiState, sizeDp: Int) {
    if (playbackState.currentArtUri != null) {
        ArtworkThumbnail(
            artUri = playbackState.currentArtUri,
            title = playbackState.currentTitle,
            modifier = Modifier.size(sizeDp.dp),
            cornerRadius = 12.dp,
            targetSizeDp = sizeDp.dp
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(AureoPalette.GoldRich.copy(alpha = 0.40f), Color(0xFF1E1B16))
                    )
                )
                .border(0.8.dp, AureoPalette.GoldLight.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = AureoPalette.GoldLight,
                modifier = Modifier.size((sizeDp * 0.42f).dp)
            )
        }
    }
}
