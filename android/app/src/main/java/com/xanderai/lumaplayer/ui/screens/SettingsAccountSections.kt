package com.xanderai.lumaplayer.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.xanderai.lumaplayer.data.backup.BackupFrequency
import com.xanderai.lumaplayer.data.backup.BackupUiState
import com.xanderai.lumaplayer.data.backup.SyncOperationType
import com.xanderai.lumaplayer.data.model.YouTubeFallbackSearchMode
import com.xanderai.lumaplayer.data.preferences.ConfigurationProfile
import com.xanderai.lumaplayer.ui.components.LumaHapticsController
import com.xanderai.lumaplayer.ui.components.YouTubeLogoBadge
import com.xanderai.lumaplayer.ui.theme.LocalLumaPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsProfilesSection(
    configProfiles: List<ConfigurationProfile>,
    activeProfileId: String?,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    haptics: LumaHapticsController,
    onCreateProfileClick: () -> Unit,
    onApplyProfile: (ConfigurationProfile) -> Unit,
    onUpdateProfile: (String) -> Unit,
    onRenameProfileClick: (ConfigurationProfile) -> Unit,
    onDeleteProfileClick: (ConfigurationProfile) -> Unit
) {
    val palette = LocalLumaPalette.current
    val highlightProfiles = highlightedTargetKey == "sec_profiles"

    SectionLabel("Perfiles de configuración")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_profiles"))
            .settingsSectionHighlight(highlightProfiles, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bookmarks,
                    contentDescription = null,
                    tint = palette.accentSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Perfiles guardados",
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (configProfiles.isEmpty()) {
                            "Guarda combinaciones de tema, efectos y ecualizador"
                        } else {
                            "${configProfiles.size} perfil(es) disponibles"
                        },
                        color = palette.textSecondary,
                        fontSize = 12.sp
                    )
                }
            }
            Button(
                onClick = {
                    haptics.tick()
                    onCreateProfileClick()
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPrimary,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Guardar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        if (configProfiles.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                configProfiles.forEach { profile ->
                    SettingsProfileCardRow(
                        profile = profile,
                        isActive = profile.id == activeProfileId,
                        haptics = haptics,
                        onApply = { onApplyProfile(profile) },
                        onUpdate = { onUpdateProfile(profile.id) },
                        onRename = { onRenameProfileClick(profile) },
                        onDelete = { onDeleteProfileClick(profile) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsProfileCardRow(
    profile: ConfigurationProfile,
    isActive: Boolean,
    haptics: LumaHapticsController,
    onApply: () -> Unit,
    onUpdate: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isActive) palette.accentSecondary.copy(alpha = 0.16f)
                else palette.glassSurface
            )
            .border(
                width = 1.dp,
                color = if (isActive) palette.accentSecondary.copy(alpha = 0.55f) else palette.glassSubtleBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable {
                haptics.impact()
                onApply()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = profile.name,
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isActive) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Perfil activo",
                        tint = palette.accentSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Text(
                text = if (isActive) "Activo · ${formatBackupDate(profile.updatedAtMs)}"
                else "Toca para aplicar · ${formatBackupDate(profile.updatedAtMs)}",
                color = palette.textSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(
            onClick = {
                haptics.tick()
                onUpdate()
            },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Save,
                contentDescription = "Actualizar con ajustes actuales",
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = {
                haptics.tick()
                onRename()
            },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Renombrar perfil",
                tint = palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = {
                haptics.tick()
                onDelete()
            },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Eliminar perfil",
                tint = Color(0xFFFF6B6B),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsBackupSection(
    backupState: BackupUiState,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    haptics: LumaHapticsController,
    onGoogleSignIn: () -> Unit,
    onAuthorizeDrive: () -> Unit,
    onStartBackupNow: () -> Unit,
    onPauseBackup: () -> Unit,
    onCancelBackupOrRestore: () -> Unit,
    onOpenRestorePicker: () -> Unit,
    onOpenFailedTracksDialog: () -> Unit,
    onOpenUnlinkConfirmDialog: () -> Unit,
    onSetAutoBackupEnabled: (Boolean) -> Unit,
    onSetAutoBackupWifiOnly: (Boolean) -> Unit,
    onSetAutoBackupFrequency: (BackupFrequency) -> Unit
) {
    val palette = LocalLumaPalette.current
    val highlightBackup = highlightedTargetKey == "sec_backup"

    SectionLabel("Copia de seguridad y cuenta")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_backup"))
            .settingsSectionHighlight(highlightBackup, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SettingsBackupAccountHeader(backupState = backupState)

        if (!backupState.account.isLinked) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accentPrimary)
                    .clickable {
                        haptics.impact()
                        onGoogleSignIn()
                    }
                    .padding(vertical = 12.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Iniciar sesión con Google",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            SettingsBackupDriveStatusRow(
                driveAuthorized = backupState.driveAuthorized,
                haptics = haptics,
                onAuthorizeDrive = onAuthorizeDrive
            )
            SettingsBackupMetricsBlock(
                backupState = backupState,
                onOpenFailedTracksDialog = onOpenFailedTracksDialog
            )
            if (backupState.isBusy || backupState.isPaused) {
                SettingsBackupProgressBlock(
                    backupState = backupState,
                    haptics = haptics,
                    onPauseBackup = onPauseBackup,
                    onStartBackupNow = onStartBackupNow,
                    onCancelBackupOrRestore = onCancelBackupOrRestore
                )
            }
            SettingsBackupActionButtons(
                isBusy = backupState.isBusy,
                isPaused = backupState.isPaused,
                haptics = haptics,
                onStartBackupNow = onStartBackupNow,
                onOpenRestorePicker = onOpenRestorePicker
            )
            SettingsBackupAutoBlock(
                autoBackupEnabled = backupState.autoBackupEnabled,
                autoBackupWifiOnly = backupState.autoBackupWifiOnly,
                autoBackupFrequency = backupState.autoBackupFrequency,
                haptics = haptics,
                onSetAutoBackupEnabled = onSetAutoBackupEnabled,
                onSetAutoBackupWifiOnly = onSetAutoBackupWifiOnly,
                onSetAutoBackupFrequency = onSetAutoBackupFrequency
            )
            TextButton(
                onClick = onOpenUnlinkConfirmDialog,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Desvincular cuenta de Google", color = palette.danger, fontSize = 12.sp)
            }
        }

        SettingsBackupStatusBanner(
            lastError = backupState.lastError,
            lastStatusMessage = backupState.lastStatusMessage
        )
    }
}

@Composable
private fun SettingsBackupAccountHeader(backupState: BackupUiState) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(palette.accentPrimary.copy(alpha = 0.18f))
                .border(1.dp, palette.glassHighlightBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!backupState.account.photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = backupState.account.photoUrl,
                    contentDescription = "Avatar de Google",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    tint = palette.accentSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (backupState.account.isLinked) {
                    backupState.account.displayName.ifBlank { backupState.account.email }
                } else {
                    "Sin cuenta vinculada"
                },
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (backupState.account.isLinked) {
                    backupState.account.email
                } else {
                    "Vincula Google para guardar canciones, playlists y ajustes en Google Drive"
                },
                color = palette.textMuted,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsBackupDriveStatusRow(
    driveAuthorized: Boolean,
    haptics: LumaHapticsController,
    onAuthorizeDrive: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (driveAuthorized) Color(0xFF34D399).copy(alpha = 0.14f)
                else palette.glassSurfaceStrong
            )
            .border(
                1.dp,
                if (driveAuthorized) Color(0xFF34D399).copy(alpha = 0.42f)
                else palette.glassSubtleBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (driveAuthorized) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = if (driveAuthorized) Color(0xFF34D399) else palette.textMuted,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (driveAuthorized) "Google Drive conectado" else "Permiso de Google Drive pendiente",
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (driveAuthorized) {
                    "Acceso limitado a la carpeta «Aureo Player Backups»"
                } else {
                    "Autoriza acceso solo a la carpeta de copias de Aureo Player"
                },
                color = palette.textMuted,
                fontSize = 11.sp
            )
        }
        if (!driveAuthorized) {
            TextButton(onClick = {
                haptics.impact()
                onAuthorizeDrive()
            }) {
                Text("Autorizar", color = palette.accentSecondary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingsBackupMetricsBlock(
    backupState: BackupUiState,
    onOpenFailedTracksDialog: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.glassSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        BackupInfoRow(
            label = "Última copia",
            value = if (backupState.lastBackupAt > 0L) formatBackupDate(backupState.lastBackupAt) else "Sin copias completadas"
        )
        BackupInfoRow(
            label = "Canciones respaldadas",
            value = "${maxOf(backupState.lastBackupSongs, backupState.syncedTracksCount)}"
        )
        BackupInfoRow(
            label = "Tamaño total de copia",
            value = if (backupState.lastBackupBytes > 0L) formatBackupBytes(backupState.lastBackupBytes) else "0 MB"
        )
        if (backupState.pendingOrFailedCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.danger.copy(alpha = 0.14f))
                    .clickable(onClick = onOpenFailedTracksDialog)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = palette.danger,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${backupState.pendingOrFailedCount} archivo(s) pendientes o con error",
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text("Ver", color = palette.accentSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingsBackupProgressBlock(
    backupState: BackupUiState,
    haptics: LumaHapticsController,
    onPauseBackup: () -> Unit,
    onStartBackupNow: () -> Unit,
    onCancelBackupOrRestore: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.accentPrimary.copy(alpha = 0.12f))
            .border(1.dp, palette.accentSecondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = backupState.currentPhaseLabel.ifBlank { "Procesando copia de seguridad…" },
            color = palette.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (backupState.currentItemName.isNotBlank()) {
            Text(
                text = backupState.currentItemName,
                color = palette.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        LinearProgressIndicator(
            progress = { backupState.progressFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = palette.accentSecondary,
            trackColor = palette.glassSubtleBorder
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${backupState.processedItems}/${backupState.totalItems} archivos",
                color = palette.textMuted,
                fontSize = 11.sp
            )
            Text(
                text = "${formatBackupBytes(backupState.transferredBytes)} / ${formatBackupBytes(backupState.totalBytes)}",
                color = palette.textMuted,
                fontSize = 11.sp
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (backupState.operationType == SyncOperationType.BACKING_UP) {
                TextButton(
                    onClick = {
                        haptics.tick()
                        onPauseBackup()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pausar")
                }
            } else if (backupState.operationType == SyncOperationType.PAUSED_BACKUP) {
                TextButton(
                    onClick = {
                        haptics.impact()
                        onStartBackupNow()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reanudar")
                }
            }
            TextButton(
                onClick = {
                    haptics.tick()
                    onCancelBackupOrRestore()
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = palette.danger, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Cancelar", color = palette.danger)
            }
        }
    }
}

@Composable
private fun SettingsBackupActionButtons(
    isBusy: Boolean,
    isPaused: Boolean,
    haptics: LumaHapticsController,
    onStartBackupNow: () -> Unit,
    onOpenRestorePicker: () -> Unit
) {
    val palette = LocalLumaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(if (!isBusy) palette.accentPrimary else palette.glassSubtleBorder)
                .clickable(enabled = !isBusy) {
                    haptics.impact()
                    onStartBackupNow()
                }
                .padding(vertical = 12.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                Text(
                    text = if (isPaused) "Reanudar copia" else "Hacer copia",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.glassSurfaceStrong)
                .clickable(enabled = !isBusy) {
                    haptics.tick()
                    onOpenRestorePicker()
                }
                .padding(vertical = 12.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(17.dp))
                Text(
                    text = "Restaurar",
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SettingsBackupAutoBlock(
    autoBackupEnabled: Boolean,
    autoBackupWifiOnly: Boolean,
    autoBackupFrequency: BackupFrequency,
    haptics: LumaHapticsController,
    onSetAutoBackupEnabled: (Boolean) -> Unit,
    onSetAutoBackupWifiOnly: (Boolean) -> Unit,
    onSetAutoBackupFrequency: (BackupFrequency) -> Unit
) {
    val palette = LocalLumaPalette.current
    SettingsToggleRow(
        icon = Icons.Rounded.Sync,
        title = "Copia automática",
        subtitle = "Respalda canciones nuevas, playlists y ajustes en segundo plano",
        checked = autoBackupEnabled,
        horizontalPadding = 0.dp,
        onCheckedChange = {
            haptics.tick()
            onSetAutoBackupEnabled(it)
        }
    )
    if (autoBackupEnabled) {
        SettingsToggleRow(
            icon = Icons.Rounded.Wifi,
            title = "Solo mediante Wi-Fi",
            subtitle = "Evita consumo de datos móviles al subir archivos",
            checked = autoBackupWifiOnly,
            horizontalPadding = 0.dp,
            onCheckedChange = {
                haptics.tick()
                onSetAutoBackupWifiOnly(it)
            }
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Frecuencia automática", color = palette.textSecondary, fontSize = 12.sp)
            SegmentedChoiceRow(
                options = listOf(
                    BackupFrequency.DAILY to "Diaria",
                    BackupFrequency.EVERY_3_DAYS to "Cada 3 días",
                    BackupFrequency.WEEKLY to "Semanal"
                ),
                selected = autoBackupFrequency,
                onSelect = { freq ->
                    haptics.tick()
                    onSetAutoBackupFrequency(freq)
                }
            )
        }
    }
}

@Composable
private fun SettingsBackupStatusBanner(
    lastError: String?,
    lastStatusMessage: String?
) {
    val palette = LocalLumaPalette.current
    if (!lastError.isNullOrBlank()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.danger.copy(alpha = 0.14f))
                .border(1.dp, palette.danger.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Text(
                text = lastError,
                color = palette.textPrimary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    } else if (!lastStatusMessage.isNullOrBlank()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.accentPrimary.copy(alpha = 0.14f))
                .padding(10.dp)
        ) {
            Text(
                text = lastStatusMessage,
                color = palette.textPrimary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsYouTubeSection(
    youtubeFallbackSearchMode: YouTubeFallbackSearchMode,
    highlightedTargetKey: String?,
    requesterFor: (String) -> BringIntoViewRequester,
    sectionAccent: Color,
    haptics: LumaHapticsController,
    onSetYouTubeFallbackMode: (YouTubeFallbackSearchMode) -> Unit
) {
    val palette = LocalLumaPalette.current
    val highlightYoutube = highlightedTargetKey == "sec_youtube"

    SectionLabel("Búsqueda online y YouTube")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requesterFor("sec_youtube"))
            .settingsSectionHighlight(highlightYoutube, sectionAccent, 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            YouTubeLogoBadge(width = 30.dp, height = 21.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Búsqueda alternativa en YouTube",
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Qué hacer cuando una búsqueda en tu biblioteca local no encuentra coincidencias",
                    color = palette.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        SegmentedChoiceRow(
            options = listOf(
                YouTubeFallbackSearchMode.CONFIRM_BEFORE_SEARCH to "Confirmar antes",
                YouTubeFallbackSearchMode.AUTOMATIC to "Automática"
            ),
            selected = youtubeFallbackSearchMode,
            onSelect = { mode ->
                haptics.tick()
                onSetYouTubeFallbackMode(mode)
            }
        )

        Text(
            text = youtubeFallbackSearchMode.subtitle,
            color = palette.textSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}
