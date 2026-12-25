package com.xanderai.lumaplayer.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.data.repository.MediaDeleteHelper
import com.xanderai.lumaplayer.ui.components.LiquidGlassCard
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class SettingsSearchEntry(
    val id: String,
    val section: String,
    val title: String,
    val subtitle: String,
    val keywords: String,
    val targetKey: String,
    val category: SettingsCategory,
    val directAction: (() -> Unit)? = null
)

internal fun buildSettingsSearchIndex(
    onOpenTimerDialog: () -> Unit,
    onOpenQueueBehaviorDialog: () -> Unit,
    onOpenDuplicatesDialog: () -> Unit,
    onOpenEqualizer: () -> Unit
): List<SettingsSearchEntry> = buildList {
    add(SettingsSearchEntry("theme", "Personalización", "Tema", "Claro, oscuro o automático", "tema claro oscuro auto modo", "sec_appearance", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("custom_bg", "Fondos", "Fondos y galería animada", "Estáticos, animados en bucle o archivo propio", "fondo personalizado predeterminado imagen gif video movimiento dinamico galeria estaticos animados eclipse", "row_custom_bg", SettingsCategory.BACKGROUNDS))
    add(SettingsSearchEntry("bg_blur", "Fondos", "Desenfoque y brillo de fondo", "Desenfoque, oscurecimiento y brillo del fondo", "blur desenfoque brillo oscurecimiento fondo", "sec_backgrounds", SettingsCategory.BACKGROUNDS))
    add(SettingsSearchEntry("dynamic_bg", "Fondos", "Fondo dinámico ambiental", "Adapta la iluminación de fondo según la carátula", "fondo dinamico ambiental caratula", "sec_backgrounds", SettingsCategory.BACKGROUNDS))
    add(SettingsSearchEntry("glass_quality", "Personalización", "Calidad y opacidad Liquid Glass", "Modo cristal, opacidad y desenfoque de tarjetas", "liquid glass cristal opacidad desenfoque tarjetas", "sec_appearance", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("accent", "Personalización", "Acento de color", "Paleta de colores del reproductor", "color acento rgb tema paleta", "sec_appearance", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("now_playing_style", "Personalización", "Diseño de reproducción", "6 estilos visuales para la pantalla Now Playing", "now playing reproductor estilos vinilo onda anillo tarjeta cristal inmersivo clasico galeria", "row_now_playing_style", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("restore_appearance", "Personalización", "Restaurar apariencia", "Volver al aspecto predeterminado", "restaurar reset apariencia", "sec_appearance", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("animations", "Personalización", "Animaciones globales", "Transiciones y fluidez de la interfaz", "animaciones transiciones fps fluidez", "sec_motion", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("library_style", "Personalización", "Estilo de visualización", "Cover Flow, Rueda 3D o Tradicional", "cover flow rueda 3d tradicional estilo biblioteca", "sec_motion", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("vertical_stack", "Personalización", "Carrusel vertical 3D", "Tarjetas apiladas y superpuestas con perspectiva", "pila vertical carrusel 3d superposicion perspectiva", "sec_motion", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("pinch_zoom", "Personalización", "Zoom dinámico con dos dedos", "Pellizcar para ajustar columnas", "pellizco zoom columnas densidad", "sec_motion", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("dynamic_colors", "Personalización", "Colores dinámicos e iluminación", "Adapta botones y reflejos a la paleta del álbum", "colores dinamicos caratula luz bateria ahorro", "sec_motion", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("gestures", "Personalización", "Gestos y vibración háptica", "Sensibilidad al deslizar y gestos en vídeo", "gestos sensibilidad deslizar haptica vibracion video", "sec_motion", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("home_layout", "Personalización", "Distribución y acciones de Inicio", "Ordenar secciones y accesos rápidos en Inicio", "inicio home distribucion secciones acciones rapidas", "sec_home_layout", SettingsCategory.PERSONALIZATION))
    add(SettingsSearchEntry("lyrics", "Reproducción", "Letras sincronizadas y karaoke", "Desplazamiento automático, karaoke y tamaño", "letras lrc karaoke fuente auto scroll", "sec_playback", SettingsCategory.PLAYBACK))
    add(SettingsSearchEntry("crossfade", "Reproducción", "Crossfade, Gapless y reanudar", "Fundido entre pistas, sin pausas y segundo plano", "crossfade gapless sin pausas reanudar segundo plano audio", "sec_playback", SettingsCategory.PLAYBACK))
    add(SettingsSearchEntry("continue_video_audio", "Reproducción", "Seguir solo audio al salir del vídeo", "Continúa reproduciendo audio al volver atrás desde un vídeo", "video audio segundo plano solo audio salir atras", "row_continue_video_audio", SettingsCategory.PLAYBACK))
    add(SettingsSearchEntry("sleep_timer", "Reproducción", "Temporizador de apagado", "Detener reproducción automáticamente", "temporizador dormir sleep timer minutos", "sec_playback", SettingsCategory.PLAYBACK, onOpenTimerDialog))
    add(SettingsSearchEntry("queue_behavior", "Reproducción", "Comportamiento de la cola", "Lista completa o pista individual", "cola lista individual queue", "sec_playback", SettingsCategory.PLAYBACK, onOpenQueueBehaviorDialog))
    add(SettingsSearchEntry("equalizer", "Reproducción", "Ecualizador y efectos 3D", "Ecualizador de 10 bandas, graves y virtualizador", "ecualizador bandas graves bass boost 3d audio", "sec_audio", SettingsCategory.PLAYBACK, onOpenEqualizer))
    add(SettingsSearchEntry("replaygain", "Reproducción", "ReplayGain y audiolibro", "Normalización, velocidad y aleatorio inteligente", "replaygain normalizacion audiolibro velocidad aleatorio exclusiones", "sec_audio", SettingsCategory.PLAYBACK))
    add(SettingsSearchEntry("library_scan", "Biblioteca", "Escaneo, permisos y caché", "Escanear biblioteca, carpetas excluidas y caché ID3", "escanear permisos duplicados excluidas cache id3 biblioteca", "sec_library", SettingsCategory.LIBRARY))
    add(SettingsSearchEntry("duplicates", "Biblioteca", "Canciones duplicadas", "Inspeccionar grupos y eliminar copias de forma segura", "duplicadas copias repetidas limpiar eliminar espacio", "sec_library", SettingsCategory.LIBRARY, onOpenDuplicatesDialog))
    if (MediaDeleteHelper.canOfferManageMediaSetting()) {
        add(SettingsSearchEntry("manage_media", "Biblioteca", "Gestión multimedia directa", "Permiso directo para eliminar pistas", "eliminar gestion directa android permiso", "sec_library", SettingsCategory.LIBRARY))
    }
    add(SettingsSearchEntry("library_tools", "Biblioteca", "Etiquetas, listas inteligentes y estadísticas", "Organización avanzada de la colección", "etiquetas listas inteligentes estadisticas tags", "sec_library_tools", SettingsCategory.LIBRARY))
    add(SettingsSearchEntry("config_profiles", "Perfiles", "Perfiles de configuración", "Guardar, cambiar, renombrar o eliminar perfiles personalizados", "perfiles ajustes configuracion guardar cambiar presets tema", "sec_profiles", SettingsCategory.PROFILES))
    add(SettingsSearchEntry("backup_drive", "Cuenta y copias", "Google Drive y cuenta", "Vincular Google, copia automática y restaurar", "google drive copia backup restaurar wifi frecuencia cuenta", "sec_backup", SettingsCategory.ACCOUNT_BACKUP))
    add(SettingsSearchEntry("youtube_fallback", "General", "Búsqueda alternativa en YouTube", "Confirmar o buscar automáticamente cuando no hay resultados locales", "youtube online busqueda alternativa", "sec_youtube", SettingsCategory.GENERAL))
    add(SettingsSearchEntry("general", "General", "Notificaciones, idioma y versión", "Avisos de nuevas canciones o vídeos y acerca de Aureo Player", "notificaciones nuevas canciones videos permisos idioma español acerca de version", "sec_general", SettingsCategory.GENERAL))
}

internal fun filterSettingsSearchEntries(
    query: String,
    index: List<SettingsSearchEntry>
): List<SettingsSearchEntry> {
    val q = query.trim().lowercase(Locale.getDefault())
    if (q.isEmpty()) return emptyList()
    val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
    return index.mapNotNull { entry ->
        val titleL = entry.title.lowercase(Locale.getDefault())
        val sectionL = entry.section.lowercase(Locale.getDefault())
        val subL = entry.subtitle.lowercase(Locale.getDefault())
        val kwL = entry.keywords.lowercase(Locale.getDefault())
        val combined = "$titleL $sectionL $subL $kwL"
        if (!tokens.all { combined.contains(it) }) return@mapNotNull null

        var score = 0
        if (titleL == q) score += 100
        if (titleL.startsWith(q)) score += 70
        if (titleL.contains(q)) score += 45
        if (sectionL.contains(q)) score += 25
        if (subL.contains(q) || kwL.contains(q)) score += 20
        tokens.forEach { tok ->
            if (titleL.contains(tok)) score += 15 else score += 8
        }
        entry to score
    }.sortedByDescending { it.second }.take(8).map { it.first }
}

@Composable
internal fun SettingsSearchResultsCard(
    searchQuery: String,
    searchResults: List<SettingsSearchEntry>,
    onSelectEntry: (SettingsSearchEntry) -> Unit
) {
    val palette = LocalLumaPalette.current
    val searchOverlayAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    LiquidGlassCard(
        cornerRadius = 20.dp,
        strong = true,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, searchOverlayAccent.copy(alpha = 0.42f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (searchResults.isEmpty()) {
                Text(
                    text = "No se encontraron ajustes para «${searchQuery.trim()}».",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            } else {
                searchResults.forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectEntry(entry) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.accentSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${entry.section} · ${entry.subtitle}",
                                color = palette.textMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BackupInfoRow(label: String, value: String) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = palette.textSecondary, fontSize = 12.sp)
        Text(value, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

internal fun formatBackupDate(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Sin fecha"
    return SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.getDefault()).format(Date(timestampMs))
}

internal fun formatBackupBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.getDefault(), "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.getDefault(), "%.1f MB", mb)
        else -> String.format(Locale.getDefault(), "%.0f KB", kb.coerceAtLeast(1.0))
    }
}

@Composable
internal fun SectionLabel(text: String) {
    val palette = LocalLumaPalette.current
    Text(
        text = text,
        color = palette.textPrimary,
        fontSize = 15.5.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
internal fun SettingsSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val palette = LocalLumaPalette.current
    val clamped = value.coerceIn(valueRange.start, valueRange.endInclusive)
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((clamped - valueRange.start) / span).coerceIn(0f, 1f)
    val valueTint = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    val gradStart = if (palette.isDark) Color(0xFF4BB8B8) else palette.accentPrimary
    val gradEnd = if (palette.isDark) Color(0xFFEBD2A0) else palette.accentSecondary
    val trackBg = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = palette.textPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            Text(valueLabel, color = valueTint, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .padding(horizontal = 8.dp)
            ) {
                val trackH = 4.dp.toPx()
                val cy = size.height / 2f
                val trackTop = cy - trackH / 2f
                val radius = CornerRadius(trackH / 2f, trackH / 2f)
                drawRoundRect(
                    color = trackBg,
                    topLeft = Offset(0f, trackTop),
                    size = Size(size.width, trackH),
                    cornerRadius = radius
                )
                val fillW = (size.width * fraction).coerceAtLeast(0f)
                if (fillW > 1f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(gradStart, gradEnd),
                            startX = 0f,
                            endX = size.width
                        ),
                        topLeft = Offset(0f, trackTop),
                        size = Size(fillW, trackH),
                        cornerRadius = radius
                    )
                }
                val thumbW = 6.dp.toPx()
                val thumbH = 16.dp.toPx()
                val thumbX = (size.width * fraction - thumbW / 2f).coerceIn(0f, (size.width - thumbW).coerceAtLeast(0f))
                drawRoundRect(
                    color = if (palette.isDark) Color(0xFFF3E2B8) else Color.White,
                    topLeft = Offset(thumbX, cy - thumbH / 2f),
                    size = Size(thumbW, thumbH),
                    cornerRadius = CornerRadius(thumbW / 2f, thumbW / 2f)
                )
            }
            Slider(
                value = clamped,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Transparent,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
internal fun <T> SegmentedChoiceRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    val palette = LocalLumaPalette.current
    val activeAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(if (palette.isDark) Color.White.copy(alpha = 0.06f) else palette.glassSubtleBorder.copy(alpha = 0.45f))
            .border(
                width = 1.dp,
                color = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder,
                shape = CircleShape
            )
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            if (palette.isDark) Color(0xFF173A3B).copy(alpha = 0.90f)
                            else palette.accentPrimary
                        } else Color.Transparent
                    )
                    .then(
                        if (isSelected && palette.isDark) {
                            Modifier.border(1.1.dp, activeAccent.copy(alpha = 0.85f), CircleShape)
                        } else Modifier
                    )
                    .clickable { onSelect(value) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = when {
                        isSelected && palette.isDark -> palette.textPrimary
                        isSelected -> Color.White
                        else -> palette.textSecondary
                    },
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

internal fun Modifier.settingsSectionHighlight(
    enabled: Boolean,
    accent: Color,
    cornerRadius: Dp = 18.dp
): Modifier = if (enabled) {
    val shape = RoundedCornerShape(cornerRadius)
    this
        .clip(shape)
        .background(accent.copy(alpha = 0.08f))
        .border(1.2.dp, accent.copy(alpha = 0.62f), shape)
        .padding(horizontal = 8.dp, vertical = 6.dp)
} else {
    this
}

@Composable
internal fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    horizontalPadding: Dp = 0.dp
) {
    val palette = LocalLumaPalette.current
    val toggleAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = horizontalPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = toggleAccent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontSize = 14.sp)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = palette.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (palette.isDark) Color(0xFF0A2424) else Color.White,
                checkedTrackColor = toggleAccent,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = if (palette.isDark) Color.White.copy(alpha = 0.72f) else palette.textMuted,
                uncheckedTrackColor = if (palette.isDark) Color.White.copy(alpha = 0.14f) else palette.glassSubtleBorder,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
internal fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    valueText: String,
    onClick: () -> Unit,
    horizontalPadding: Dp = 0.dp
) {
    val palette = LocalLumaPalette.current
    val navAccent = if (palette.isDark) Color(0xFF67D8BC) else palette.accentSecondary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = horizontalPadding, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = navAccent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, color = palette.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(valueText, color = palette.textMuted, fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
internal fun ProfileNameDialog(
    title: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text("Ej. Noche, Coche, Máxima calidad") }
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) onConfirm(trimmed)
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
