package com.xanderai.lumaplayer.studio.ui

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import coil.request.ImageRequest
import com.xanderai.lumaplayer.data.model.VideoItem
import com.xanderai.lumaplayer.studio.data.StudioProjectRepository
import com.xanderai.lumaplayer.studio.engine.StudioVideoExporter
import com.xanderai.lumaplayer.studio.model.StudioExportState
import com.xanderai.lumaplayer.studio.model.StudioProject
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.components.LumaGlassTier
import com.xanderai.lumaplayer.ui.components.formatDuration
import com.xanderai.lumaplayer.ui.components.rememberLumaHaptics
import com.xanderai.lumaplayer.ui.screens.AureoCyan
import com.xanderai.lumaplayer.ui.screens.AureoGoldLight
import com.xanderai.lumaplayer.ui.screens.AureoGoldRich
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun StudioHubScreen(
    studioRepository: StudioProjectRepository,
    studioExporter: StudioVideoExporter,
    videos: List<VideoItem>,
    onBack: () -> Unit,
    onOpenProject: (String) -> Unit
) {
    val palette = LocalLumaPalette.current
    val haptics = rememberLumaHaptics()
    val scope = rememberCoroutineScope()

    val projects by studioRepository.projects.collectAsState()
    val exportState by studioExporter.exportState.collectAsState()

    var showLibraryPicker by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<StudioProject?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<StudioProject?>(null) }
    var errorBanner by remember { mutableStateOf<String?>(null) }

    var missingProjectIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    LaunchedEffect(projects) {
        val missing = mutableSetOf<String>()
        projects.forEach { proj ->
            val validation = studioRepository.validateProjectSources(proj)
            if (validation.hasMissing) missing.add(proj.id)
        }
        missingProjectIds = missing
    }

    val externalVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val clip = studioRepository.buildClipFromUri(uri)
                if (clip != null) {
                    val now = System.currentTimeMillis()
                    val created = StudioProject(
                        id = studioRepository.newId(),
                        name = clip.title,
                        createdAtMs = now,
                        updatedAtMs = now,
                        clips = listOf(clip)
                    )
                    studioRepository.saveProject(created)
                    onOpenProject(created.id)
                } else {
                    errorBanner = "No se pudo leer el vídeo seleccionado del dispositivo."
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptics.tick()
                    onBack()
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Volver",
                    tint = palette.textPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Aureo Video Studio",
                    color = palette.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Editor local · Sin marcas ni nube",
                    color = palette.textSecondary,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(AureoGoldRich.copy(alpha = 0.20f))
                    .border(1.dp, AureoGoldLight.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "v1.0",
                    color = AureoGoldLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active export status banner if running/completed
        when (val exp = exportState) {
            is StudioExportState.Exporting -> {
                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    tier = LumaGlassTier.CHROME,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = exp.stageLabel,
                                color = AureoGoldLight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${(exp.progress * 100).toInt()}%",
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { exp.progress.coerceIn(0f, 1f) },
                            color = AureoGoldLight,
                            trackColor = palette.glassSubtleBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
            is StudioExportState.Completed -> {
                LiquidGlassCard(
                    cornerRadius = 18.dp,
                    tier = LumaGlassTier.CHROME,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Último vídeo exportado",
                                color = AureoCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = exp.displayName,
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = { studioExporter.resetStateIfTerminal() }) {
                            Text("Cerrar", color = AureoGoldLight)
                        }
                    }
                }
            }
            else -> Unit
        }

        if (errorBanner != null) {
            LiquidGlassCard(
                cornerRadius = 14.dp,
                tier = LumaGlassTier.BASE,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = palette.danger)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorBanner.orEmpty(),
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { errorBanner = null }) {
                        Text("OK", color = AureoGoldLight)
                    }
                }
            }
        }

        // Hero Action Panel
        LiquidGlassCard(
            cornerRadius = 24.dp,
            strong = true,
            tier = LumaGlassTier.MODAL,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Crear o editar vídeo",
                    color = palette.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Recorta clips, mezcla canciones de tu biblioteca, aplica color, filtros y exporta en MP4 localmente.",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(AureoGoldLight, AureoGoldRich)))
                            .clickable {
                                haptics.impact()
                                scope.launch {
                                    val blank = studioRepository.createEmptyProject()
                                    onOpenProject(blank.id)
                                }
                            }
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color(0xFF0B0E13),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Nuevo proyecto",
                                color = Color(0xFF0B0E13),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.glassSurface)
                            .border(1.dp, AureoCyan.copy(alpha = 0.50f), RoundedCornerShape(16.dp))
                            .clickable {
                                haptics.tick()
                                showLibraryPicker = true
                            }
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideoLibrary,
                                contentDescription = null,
                                tint = AureoCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "De biblioteca",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.glassSurface.copy(alpha = 0.55f))
                        .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.tick()
                            externalVideoPicker.launch(arrayOf("video/*"))
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = AureoGoldLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Importar archivo de vídeo del almacenamiento",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Proyectos recientes",
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${projects.size} guardado(s)",
                color = palette.textMuted,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (projects.isEmpty()) {
            LiquidGlassCard(
                cornerRadius = 20.dp,
                tier = LumaGlassTier.BASE,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = AureoGoldLight.copy(alpha = 0.7f),
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aún no tienes proyectos guardados",
                        color = palette.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Crea uno nuevo o abre cualquier vídeo desde tu biblioteca para empezar a editar.",
                        color = palette.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(projects, key = { it.id }) { project ->
                    StudioProjectCard(
                        project = project,
                        hasMissingSource = project.id in missingProjectIds,
                        onOpen = {
                            haptics.tick()
                            onOpenProject(project.id)
                        },
                        onRename = {
                            renameTarget = project
                            renameText = project.name
                        },
                        onDelete = {
                            deleteTarget = project
                        }
                    )
                }
            }
        }
    }

    if (showLibraryPicker) {
        StudioVideoLibraryPickerDialog(
            videos = videos,
            onDismiss = { showLibraryPicker = false },
            onSelectVideo = { video ->
                showLibraryPicker = false
                scope.launch {
                    val created = studioRepository.createProjectFromVideo(video)
                    onOpenProject(created.id)
                }
            },
            onOpenExternalDocument = {
                showLibraryPicker = false
                externalVideoPicker.launch(arrayOf("video/*"))
            }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Renombrar proyecto") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Nombre del proyecto") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            studioRepository.renameProject(target.id, renameText)
                            renameTarget = null
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("¿Eliminar proyecto?") },
            text = {
                Text(
                    "Se eliminará el proyecto «${target.name}» de Aureo Video Studio. Tus archivos de vídeo y música originales en el dispositivo NO se borrarán."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            studioRepository.deleteProject(target.id)
                            deleteTarget = null
                        }
                    }
                ) {
                    Text("Eliminar proyecto", color = palette.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun StudioProjectCard(
    project: StudioProject,
    hasMissingSource: Boolean,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalLumaPalette.current
    val context = LocalContext.current
    var menuExpanded by remember { mutableStateOf(false) }

    val thumbUri = project.clips.firstOrNull()?.sourceUri
    val thumbReq = remember(context, thumbUri) {
        thumbUri?.let {
            ImageRequest.Builder(context)
                .data(Uri.parse(it))
                .size(180)
                .crossfade(false)
                .build()
        }
    }
    val dateLabel = remember(project.updatedAtMs) {
        SimpleDateFormat("dd MMM · HH:mm", Locale.getDefault()).format(Date(project.updatedAtMs))
    }

    LiquidGlassCard(
        cornerRadius = 18.dp,
        tier = LumaGlassTier.BASE,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 76.dp, height = 54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0E141D))
                    .border(1.dp, palette.glassSubtleBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (thumbReq != null) {
                    AsyncImage(
                        model = thumbReq,
                        contentDescription = project.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = null,
                        tint = AureoGoldLight.copy(alpha = 0.7f),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.name,
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${project.clips.size} clip(s) · ${formatDuration(project.totalDurationMs)} · ${project.exportConfig.resolution.label}",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = dateLabel,
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                    if (hasMissingSource) {
                        Text(
                            text = "Falta archivo",
                            color = Color(0xFFFFB74D),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Opciones de proyecto",
                        tint = palette.textSecondary
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Continuar editando") },
                        leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onOpen()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Renombrar") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar proyecto", color = palette.danger) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = palette.danger) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
