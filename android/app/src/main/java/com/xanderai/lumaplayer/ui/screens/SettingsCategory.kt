package com.xanderai.lumaplayer.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette

enum class SettingsCategory(
    val routeKey: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentHex: Long,
    val glowRight: Boolean
) {
    GENERAL(
        routeKey = "general",
        title = "General",
        description = "Idioma, notificaciones, búsqueda en YouTube y acerca de",
        icon = Icons.Rounded.Settings,
        accentHex = 0xFFEBC986,
        glowRight = false
    ),
    ACCOUNT_BACKUP(
        routeKey = "account_backup",
        title = "Cuenta de Google y copias de seguridad",
        description = "Sincronizar cuenta, respaldar biblioteca y configuraciones",
        icon = Icons.Rounded.AccountCircle,
        accentHex = 0xFFEBC986,
        glowRight = true
    ),
    PERSONALIZATION(
        routeKey = "personalization",
        title = "Personalización",
        description = "Temas, cristal, estilos de reproducción, 3D e Inicio",
        icon = Icons.Rounded.Brush,
        accentHex = 0xFF67D8BC,
        glowRight = false
    ),
    BACKGROUNDS(
        routeKey = "backgrounds",
        title = "Fondos",
        description = "Fondos predeterminados, animados, archivo propio y ajustes",
        icon = Icons.Rounded.Image,
        accentHex = 0xFFEBC986,
        glowRight = true
    ),
    PLAYBACK(
        routeKey = "playback",
        title = "Reproducción",
        description = "Ecualizador, ReplayGain, letras, crossfade y cola",
        icon = Icons.Rounded.GraphicEq,
        accentHex = 0xFFEBC986,
        glowRight = false
    ),
    LIBRARY(
        routeKey = "library",
        title = "Biblioteca",
        description = "Escanear carpetas, duplicados, etiquetas y estadísticas",
        icon = Icons.Rounded.Folder,
        accentHex = 0xFF67D8BC,
        glowRight = true
    ),
    PROFILES(
        routeKey = "profiles",
        title = "Perfiles de personalización guardados",
        description = "Administrar tus perfiles de diseño y temas guardados",
        icon = Icons.Rounded.Bookmark,
        accentHex = 0xFFEBC986,
        glowRight = false
    );

    companion object {
        fun fromRouteKey(key: String?): SettingsCategory? =
            entries.firstOrNull { it.routeKey == key }
    }
}

@Composable
internal fun SettingsCategoryCard(
    category: SettingsCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLumaPalette.current
    val accent = if (palette.isDark) Color(category.accentHex) else {
        if (category.accentHex == 0xFF67D8BC) palette.accentSecondary else palette.accentPrimary
    }
    val shape = RoundedCornerShape(18.dp)

    val containerBrush = if (palette.isDark) {
        if (category.glowRight) {
            Brush.horizontalGradient(
                0.00f to Color(0xFF101821).copy(alpha = 0.88f),
                0.68f to Color(0xFF131D27).copy(alpha = 0.86f),
                1.00f to accent.copy(alpha = 0.22f)
            )
        } else {
            Brush.horizontalGradient(
                0.00f to accent.copy(alpha = 0.20f),
                0.32f to Color(0xFF131D27).copy(alpha = 0.86f),
                1.00f to Color(0xFF101821).copy(alpha = 0.88f)
            )
        }
    } else {
        Brush.horizontalGradient(
            listOf(
                palette.glassSurface.copy(alpha = 0.90f),
                accent.copy(alpha = 0.14f)
            )
        )
    }

    val borderBrush = if (category.glowRight) {
        Brush.horizontalGradient(
            0.00f to Color.White.copy(alpha = if (palette.isDark) 0.14f else 0.35f),
            0.58f to Color.White.copy(alpha = if (palette.isDark) 0.10f else 0.25f),
            1.00f to accent.copy(alpha = if (palette.isDark) 0.62f else 0.45f)
        )
    } else {
        Brush.horizontalGradient(
            0.00f to accent.copy(alpha = if (palette.isDark) 0.62f else 0.45f),
            0.42f to Color.White.copy(alpha = if (palette.isDark) 0.12f else 0.28f),
            1.00f to Color.White.copy(alpha = if (palette.isDark) 0.12f else 0.28f)
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = category.title,
                color = palette.textPrimary,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
            Text(
                text = category.description,
                color = palette.textSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
