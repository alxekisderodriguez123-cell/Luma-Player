package com.xanderai.lumaplayer.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.data.converter.Mp3ConversionResult
import com.xanderai.lumaplayer.data.converter.Mp4ToMp3Converter
import com.xanderai.lumaplayer.data.converter.VideoAudioProbe
import com.xanderai.lumaplayer.data.model.VideoItem
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.aureoHeaderGlow
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.AureoPalette
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Reusable offline MP4 -> real MP3 converter screen.
 * Accessible from both the side drawer and the active VideoPlayerScreen.
 */
@Composable
fun Mp4ToMp3Screen(
    initialVideo: VideoItem? = null,
    initialVideoUri: Uri? = null,
    onBack: () -> Unit,
    onConversionSuccess: () -> Unit = {}
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedUri by remember(initialVideo, initialVideoUri) {
        mutableStateOf(initialVideo?.contentUri ?: initialVideoUri)
    }
    var probe by remember { mutableStateOf<VideoAudioProbe?>(null) }
    var isProbing by remember { mutableStateOf(false) }
    var outputBaseName by remember { mutableStateOf(initialVideo?.title?.let { Mp4ToMp3Converter.suggestBaseName(it) }.orEmpty()) }
    var selectedBitrateKbps by remember { mutableIntStateOf(192) }

    var activeJob by remember { mutableStateOf<Job?>(null) }
    var isConverting by remember { mutableStateOf(false) }
    var progressPhase by remember { mutableStateOf("") }
    var progressFraction by remember { mutableFloatStateOf(0f) }
    var conversionResult by remember { mutableStateOf<Mp3ConversionResult?>(null) }

    LaunchedEffect(selectedUri) {
        val uri = selectedUri ?: run {
            probe = null
            return@LaunchedEffect
        }
        isProbing = true
        conversionResult = null
        val inspected = Mp4ToMp3Converter.probeVideoAudio(context, uri)
        probe = inspected
        if (outputBaseName.isBlank()) {
            outputBaseName = Mp4ToMp3Converter.suggestBaseName(inspected.displayName)
        }
        isProbing = false
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            outputBaseName = ""
            conversionResult = null
        }
    }

    val saveMp3Launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/mpeg")
    ) { destUri ->
        val srcUri = selectedUri ?: return@rememberLauncherForActivityResult
        if (destUri == null) return@rememberLauncherForActivityResult
        val finalName = Mp4ToMp3Converter.ensureMp3Extension(outputBaseName)
        isConverting = true
        progressPhase = "Preparando conversión…"
        progressFraction = 0.02f
        conversionResult = null

        activeJob = scope.launch {
            val result = Mp4ToMp3Converter.convertToMp3(
                context = context,
                sourceUri = srcUri,
                destinationUri = destUri,
                outputFileName = finalName,
                bitrateKbps = selectedBitrateKbps,
                onProgress = { p ->
                    progressPhase = p.phase
                    progressFraction = p.fraction
                }
            )
            conversionResult = result
            isConverting = false
            activeJob = null
            if (result is Mp3ConversionResult.Success) {
                haptics.impact()
                onConversionSuccess()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .aureoHeaderGlow(heightDp = 220f, intensity = 0.92f)
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    if (!isConverting) {
                        haptics.tick()
                        onBack()
                    }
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
                    text = "MP4 a MP3",
                    color = if (palette.isDark) AureoPalette.GoldLight else palette.textPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Conversión local sin conexión · Codificador LAME",
                    color = palette.textMuted,
                    fontSize = 11.5.sp
                )
            }
            Icon(
                imageVector = Icons.Rounded.AudioFile,
                contentDescription = null,
                tint = AureoPalette.GoldLight,
                modifier = Modifier.size(25.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Source selection card
            LiquidGlassCard(cornerRadius = 22.dp, tier = LumaGlassTier.CARD, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = AureoPalette.GoldLight,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Vídeo de origen",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                haptics.tick()
                                pickVideoLauncher.launch(arrayOf("video/*"))
                            },
                            enabled = !isConverting,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedUri == null) "Elegir" else "Cambiar", fontSize = 12.5.sp)
                        }
                    }

                    when {
                        selectedUri == null -> {
                            Text(
                                text = "Selecciona un archivo MP4, MKV, WebM o MOV del dispositivo para extraer y codificar su pista de audio a un MP3 real.",
                                color = palette.textSecondary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                        isProbing -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = AureoPalette.GoldLight,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text("Analizando pista de audio…", color = palette.textSecondary, fontSize = 13.sp)
                            }
                        }
                        probe != null -> {
                            val info = probe!!
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = info.displayName,
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (info.hasAudioTrack) {
                                    val sizeLabel = if (info.sizeBytes > 0L) {
                                        String.format(Locale.US, "%.1f MB", info.sizeBytes / (1024f * 1024f))
                                    } else "Tamaño n/d"
                                    val chLabel = when (info.channelCount) {
                                        1 -> "Mono"
                                        2 -> "Estéreo"
                                        else -> "${info.channelCount} ch"
                                    }
                                    Text(
                                        text = "${Mp4ToMp3Converter.formatMimeLabel(info.audioMime)} · ${info.sampleRate / 1000} kHz · $chLabel · ${formatDuration(info.durationMs)} · $sizeLabel",
                                        color = AureoPalette.GoldSoft,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = palette.danger, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = info.errorReason ?: "No se detectó pista de audio.",
                                            color = palette.danger,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Output settings card
            if (probe?.hasAudioTrack == true) {
                LiquidGlassCard(cornerRadius = 22.dp, tier = LumaGlassTier.CARD, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = AureoPalette.GoldLight, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Archivo MP3 de salida",
                                color = palette.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = outputBaseName,
                            onValueChange = { outputBaseName = it },
                            enabled = !isConverting,
                            label = { Text("Nombre del archivo") },
                            suffix = { Text(".mp3", color = AureoPalette.GoldSoft, fontWeight = FontWeight.SemiBold) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AureoPalette.GoldLight,
                                unfocusedBorderColor = palette.glassSubtleBorder,
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Calidad de audio (bitrate)",
                            color = palette.textSecondary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Mp4ToMp3Converter.SUPPORTED_BITRATES_KBPS.forEach { kbps ->
                                val active = selectedBitrateKbps == kbps
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (active) AureoPalette.GoldRich.copy(alpha = 0.28f)
                                            else if (palette.isDark) Color.White.copy(alpha = 0.06f)
                                            else Color.Black.copy(alpha = 0.05f)
                                        )
                                        .border(
                                            width = if (active) 1.2.dp else 0.9.dp,
                                            color = if (active) AureoPalette.GoldLight else palette.glassSubtleBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable(enabled = !isConverting) {
                                            haptics.tick()
                                            selectedBitrateKbps = kbps
                                        }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$kbps",
                                        color = if (active) AureoPalette.GoldLight else palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                        Text(
                            text = "kbps · El audio se decodifica a PCM 16-bit y se recodifica a MP3 real compatible con cualquier reproductor.",
                            color = palette.textMuted,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Progress card
            if (isConverting) {
                LiquidGlassCard(cornerRadius = 22.dp, tier = LumaGlassTier.CARD, strong = true, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = progressPhase.ifBlank { "Convirtiendo…" },
                                color = palette.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${(progressFraction * 100f).toInt()}%",
                                color = AureoPalette.GoldLight,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progressFraction.coerceIn(0f, 1f) },
                            color = AureoPalette.GoldLight,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                        )
                        OutlinedButton(
                            onClick = {
                                haptics.tick()
                                activeJob?.cancel()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cancelar")
                        }
                    }
                }
            }

            // Result card
            when (val res = conversionResult) {
                is Mp3ConversionResult.Success -> {
                    LiquidGlassCard(
                        cornerRadius = 22.dp,
                        tier = LumaGlassTier.CARD,
                        borderColors = listOf(AureoPalette.GoldLight, Color(0xFF34A853), AureoPalette.GoldLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF52D17A), modifier = Modifier.size(26.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("MP3 guardado correctamente", color = palette.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = res.fileName,
                                    color = AureoPalette.GoldLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                val mb = String.format(Locale.US, "%.2f MB", res.outputBytes / (1024f * 1024f))
                                Text(
                                    text = "$mb · ${res.bitrateKbps} kbps · ${res.sampleRate / 1000} kHz · ${formatDuration(res.durationMs)}",
                                    color = palette.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
                is Mp3ConversionResult.Failure -> {
                    LiquidGlassCard(
                        cornerRadius = 22.dp,
                        tier = LumaGlassTier.CARD,
                        borderColors = listOf(palette.danger, palette.danger.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = palette.danger, modifier = Modifier.size(24.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("No se pudo convertir", color = palette.textPrimary, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                                Text(res.reason, color = palette.textSecondary, fontSize = 12.5.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                }
                Mp3ConversionResult.Cancelled -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, AureoPalette.GoldLight.copy(alpha = 0.32f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Conversión cancelada. No quedaron archivos parciales.",
                            color = palette.textSecondary,
                            fontSize = 12.5.sp
                        )
                    }
                }
                null -> Unit
            }
        }

        // Primary Action Button anchored cleanly at bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            val canStart = probe?.hasAudioTrack == true && !isConverting && !isProbing
            Button(
                onClick = {
                    haptics.impact()
                    val suggested = Mp4ToMp3Converter.ensureMp3Extension(outputBaseName)
                    saveMp3Launcher.launch(suggested)
                },
                enabled = canStart,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AureoPalette.GoldRich,
                    contentColor = Color(0xFF14110A),
                    disabledContainerColor = Color.White.copy(alpha = 0.12f),
                    disabledContentColor = palette.textMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isConverting) "Convirtiendo…" else "Elegir destino y convertir a MP3",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
