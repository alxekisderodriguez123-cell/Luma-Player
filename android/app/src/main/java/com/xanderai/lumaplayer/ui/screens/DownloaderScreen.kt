package com.xanderai.lumaplayer.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.xanderai.lumaplayer.data.downloader.AnalyzedMedia
import com.xanderai.lumaplayer.data.downloader.AureoDownloaderManager
import com.xanderai.lumaplayer.data.downloader.DownloadAvailability
import com.xanderai.lumaplayer.data.downloader.DownloadPlatform
import com.xanderai.lumaplayer.data.downloader.DownloadTaskRecord
import com.xanderai.lumaplayer.data.downloader.DownloadTaskStatus
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.YouTubeLogoBadge
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.util.Locale

@Composable
fun DownloaderScreen(
    manager: AureoDownloaderManager,
    initialUrl: String? = null,
    contextTitle: String? = null,
    onBack: () -> Unit,
    onOpenYouTubeVideo: (String) -> Unit
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val accent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary

    val uiState by manager.uiState.collectAsState()
    var lastConsumedKey by rememberSaveable { mutableStateOf<String?>(null) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri: Uri? ->
        if (treeUri != null) {
            manager.updateStorageTree(treeUri)
        }
    }

    LaunchedEffect(initialUrl, contextTitle) {
        val key = "${initialUrl.orEmpty()}||${contextTitle.orEmpty()}"
        if ((initialUrl?.isNotBlank() == true || contextTitle?.isNotBlank() == true) && key != lastConsumedKey) {
            lastConsumedKey = key
            manager.prepareFromEntryPoint(url = initialUrl, contextTitle = contextTitle)
        }
    }

    val hasFinishedHistory = remember(uiState.tasks) { uiState.tasks.any { !it.isActive } }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Aureo Downloader",
                    color = palette.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "YouTube · enlaces directos MP3 / MP4",
                    color = palette.textMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = {
                haptics.tick()
                folderPicker.launch(null)
            }) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = "Elegir carpeta de descarga",
                    tint = palette.textSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Optional context banner (e.g. opened from local video player)
            if (!uiState.contextNotice.isNullOrBlank()) {
                item(key = "dl_context_notice") {
                    LiquidGlassCard(cornerRadius = 16.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = uiState.contextNotice.orEmpty(),
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { manager.clearContextNotice() },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Ocultar aviso",
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Input & Analyze Card
            item(key = "dl_input_card") {
                LiquidGlassCard(cornerRadius = 22.dp, strong = true, tier = LumaGlassTier.CARD) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.urlInput,
                            onValueChange = { manager.updateUrlInput(it) },
                            placeholder = {
                                Text(
                                    text = "Pega un enlace de YouTube o MP3/MP4…",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 13.5.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Link,
                                    contentDescription = null,
                                    tint = accent
                                )
                            },
                            trailingIcon = {
                                if (uiState.urlInput.isNotEmpty()) {
                                    IconButton(onClick = { manager.updateUrlInput("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Limpiar enlace",
                                            tint = palette.textMuted
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                manager.analyzeUrl()
                            }),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = palette.glassSubtleBorder,
                                focusedContainerColor = Color.Black.copy(alpha = if (palette.isDark) 0.22f else 0.04f),
                                unfocusedContainerColor = Color.Black.copy(alpha = if (palette.isDark) 0.16f else 0.02f),
                                focusedTextColor = palette.textPrimary,
                                unfocusedTextColor = palette.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.65f))
                                    .border(1.dp, palette.glassSubtleBorder, CircleShape)
                                    .clickable {
                                        haptics.tick()
                                        val pasted = clipboard.getText()?.text?.trim().orEmpty()
                                        if (pasted.isNotEmpty()) {
                                            manager.updateUrlInput(pasted)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = null,
                                    tint = palette.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Pegar",
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(accent)
                                    .clickable(enabled = !uiState.isAnalyzing) {
                                        haptics.impact()
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        manager.analyzeUrl()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (uiState.isAnalyzing) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF06131B),
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Analizando…",
                                        color = Color(0xFF06131B),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = null,
                                        tint = Color(0xFF06131B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Analizar enlace",
                                        color = Color(0xFF06131B),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Storage destination line
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { folderPicker.launch(null) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = uiState.storageConfig.displayLabel,
                                    color = palette.textMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (uiState.storageConfig.customTreeUri != null) {
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { manager.resetStorageToDefault() }
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Restore,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Predeterminada",
                                        color = accent,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action status toast/banner
            if (!uiState.lastActionMessage.isNullOrBlank()) {
                item(key = "dl_action_msg") {
                    LiquidGlassCard(cornerRadius = 14.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.lastActionMessage.orEmpty(),
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { manager.clearLastActionMessage() },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Cerrar",
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Analyze error card with Retry
            if (!uiState.analyzeError.isNullOrBlank()) {
                item(key = "dl_analyze_error") {
                    LiquidGlassCard(cornerRadius = 18.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = palette.danger,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "No se pudo preparar la descarga",
                                    color = palette.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = uiState.analyzeError.orEmpty(),
                                color = palette.textSecondary,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp
                            )
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { manager.analyzeUrl() }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reintentar", color = accent, fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Analyzed Media Card
            uiState.analyzedMedia?.let { media ->
                item(key = "dl_analyzed_${media.canonicalUrl}") {
                    AnalyzedMediaCard(
                        media = media,
                        selectedOptionId = uiState.selectedOptionId,
                        accent = accent,
                        mp3TranscodingAvailable = manager.formatConverter.isMp3TranscodingAvailable,
                        onSelectOption = { manager.selectOption(it) },
                        onStartDownload = {
                            haptics.impact()
                            manager.startSelectedDownload()
                        },
                        onPlayYouTube = { vid ->
                            haptics.tick()
                            onOpenYouTubeVideo(vid)
                        },
                        onOpenExternal = { url ->
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }

            // History header
            item(key = "dl_history_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, start = 2.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Descargas e historial (${uiState.tasks.size})",
                        color = palette.textPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (hasFinishedHistory) {
                        TextButton(onClick = {
                            haptics.tick()
                            manager.clearFinishedHistory()
                        }) {
                            Text(
                                text = "Limpiar historial",
                                color = accent,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            if (uiState.tasks.isEmpty()) {
                item(key = "dl_history_empty") {
                    LiquidGlassCard(cornerRadius = 18.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = palette.textMuted,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Aún no hay descargas",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Las descargas activas continúan aunque salgas de esta pantalla y se guardan automáticamente en tu biblioteca.",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.tasks,
                    key = { "dl_task_${it.id}" }
                ) { task ->
                    DownloadTaskCard(
                        task = task,
                        accent = accent,
                        onCancel = {
                            haptics.tick()
                            manager.cancelTask(task.id)
                        },
                        onRetry = {
                            haptics.impact()
                            manager.retryTask(task.id)
                        },
                        onRemove = {
                            haptics.tick()
                            manager.removeTaskFromHistory(task.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyzedMediaCard(
    media: AnalyzedMedia,
    selectedOptionId: String?,
    accent: Color,
    mp3TranscodingAvailable: Boolean,
    onSelectOption: (String) -> Unit,
    onStartDownload: () -> Unit,
    onPlayYouTube: (String) -> Unit,
    onOpenExternal: (String) -> Unit
) {
    val palette = LocalLumaPalette.current
    LiquidGlassCard(cornerRadius = 22.dp, strong = true, tier = LumaGlassTier.CARD) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (media.platform == DownloadPlatform.YOUTUBE) {
                    YouTubeLogoBadge(width = 24.dp, height = 16.dp)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = media.platform.displayName,
                    color = accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (media.durationLabel.isNotBlank()) {
                    Text(
                        text = "· ${media.durationLabel}",
                        color = if (media.isLive) Color(0xFFFF6B81) else palette.textMuted,
                        fontSize = 11.5.sp,
                        fontWeight = if (media.isLive) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (media.thumbnailUrl.isNotBlank()) {
                    AsyncImage(
                        model = media.thumbnailUrl,
                        contentDescription = media.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(108.dp)
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.35f))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val isAudio = media.options.firstOrNull()?.format?.isAudio == true
                        Icon(
                            imageVector = if (isAudio) Icons.Rounded.AudioFile else Icons.Rounded.VideoFile,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = media.title,
                        color = palette.textPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 19.sp
                    )
                    if (media.author.isNotBlank()) {
                        Text(
                            text = media.author,
                            color = palette.textSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (media.availability == DownloadAvailability.READY && media.options.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Formato y calidad disponibles",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    media.options.forEach { option ->
                        val selected = option.optionId == selectedOptionId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) accent.copy(alpha = 0.18f)
                                    else Color.White.copy(alpha = if (palette.isDark) 0.05f else 0.55f)
                                )
                                .border(
                                    width = if (selected) 1.3.dp else 1.dp,
                                    color = if (selected) accent else palette.glassSubtleBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectOption(option.optionId) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (option.format.isAudio) Icons.Rounded.AudioFile else Icons.Rounded.VideoFile,
                                    contentDescription = null,
                                    tint = if (selected) accent else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = option.format.label,
                                        color = palette.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = option.qualityLabel,
                                        color = palette.textMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            if (option.fileSizeBytes != null && option.fileSizeBytes > 0L) {
                                Text(
                                    text = formatDownloadBytes(option.fileSizeBytes),
                                    color = palette.textSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    if (!mp3TranscodingAvailable && media.options.none { it.format.isAudio }) {
                        Text(
                            text = "La conversión local a MP3 no está disponible en este dispositivo; se muestran únicamente los formatos reales entregados por la fuente.",
                            color = palette.textMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(accent)
                        .clickable(onClick = onStartDownload)
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = Color(0xFF06131B),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Descargar y guardar en Aureo",
                        color = Color(0xFF06131B),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Honest platform notice — zero fake downloads
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = if (palette.isDark) 0.06f else 0.55f))
                        .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = media.availabilityMessage
                            ?: "No hay formatos descargables directos disponibles para este enlace.",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (media.supportsInlinePlayback && !media.externalId.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(accent)
                                .clickable { onPlayYouTube(media.externalId) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF06131B),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Reproducir",
                                color = Color(0xFF06131B),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (palette.isDark) 0.08f else 0.65f))
                                .border(1.dp, palette.glassSubtleBorder, CircleShape)
                                .clickable { onOpenExternal(media.canonicalUrl) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = palette.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Abrir en YouTube",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadTaskCard(
    task: DownloadTaskRecord,
    accent: Color,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onRemove: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val statusColor = when (task.status) {
        DownloadTaskStatus.COMPLETED -> accent
        DownloadTaskStatus.FAILED -> palette.danger
        DownloadTaskStatus.CANCELLED -> palette.textMuted
        else -> palette.accentSecondary
    }

    LiquidGlassCard(cornerRadius = 18.dp, tier = LumaGlassTier.ROW, enableBackdropBlur = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            task.status == DownloadTaskStatus.COMPLETED -> Icons.Rounded.CheckCircle
                            task.status == DownloadTaskStatus.FAILED -> Icons.Rounded.ErrorOutline
                            task.format.isAudio -> Icons.Rounded.AudioFile
                            else -> Icons.Rounded.VideoFile
                        },
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = task.title,
                        color = palette.textPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = buildString {
                        append(task.format.extension.uppercase(Locale.US))
                        append(" · ")
                        append(task.status.label)
                        if (task.bytesDownloaded > 0L || task.totalBytes > 0L) {
                            append(" · ")
                            append(formatDownloadBytes(task.bytesDownloaded))
                            if (task.totalBytes > 0L) {
                                append(" / ")
                                append(formatDownloadBytes(task.totalBytes))
                            }
                        }
                    }
                    Text(
                        text = meta,
                        color = statusColor,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (task.importedToLibrary && task.status == DownloadTaskStatus.COMPLETED) {
                        Text(
                            text = "Guardado en ${task.storageLabel} · Integrado en biblioteca",
                            color = palette.textMuted,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                when {
                    task.isActive -> {
                        IconButton(onClick = onCancel, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancelar descarga",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    task.status == DownloadTaskStatus.FAILED || task.status == DownloadTaskStatus.CANCELLED -> {
                        IconButton(onClick = onRetry, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reintentar descarga",
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onRemove, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Eliminar del historial",
                                tint = palette.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    else -> {
                        IconButton(onClick = onRemove, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Eliminar del historial",
                                tint = palette.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (task.isActive) {
                val frac = task.progressFraction
                if (frac != null) {
                    LinearProgressIndicator(
                        progress = { frac },
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                    )
                } else {
                    LinearProgressIndicator(
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                    )
                }
            }

            if (!task.errorMessage.isNullOrBlank()) {
                Text(
                    text = task.errorMessage.orEmpty(),
                    color = palette.danger,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

private fun formatDownloadBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
        kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
        else -> "$bytes B"
    }
}
