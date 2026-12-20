package com.xanderai.lumaplayer.data.repository

import android.Manifest
import android.app.RecoverableSecurityException
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.xanderai.lumaplayer.data.model.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

sealed class DeleteMediaOutcome {
    data object Deleted : DeleteMediaOutcome()
    data class NeedsIntentSenderApproval(val intentSender: IntentSender) : DeleteMediaOutcome()
    data object NeedsLegacyWritePermission : DeleteMediaOutcome()
    data class Failed(val message: String) : DeleteMediaOutcome()
}

object MediaDeleteHelper {

    fun canOfferManageMediaSetting(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    fun canManageMediaSilently(context: Context): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && MediaStore.canManageMedia(context)
    }

    fun createManageMediaSettingsIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        return Intent(
            Settings.ACTION_REQUEST_MANAGE_MEDIA,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    suspend fun attemptPermanentAudioDelete(
        context: Context,
        track: AudioTrack
    ): DeleteMediaOutcome = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (canManageMediaSilently(context)) {
                val directDeleted = runCatching {
                    context.contentResolver.delete(track.contentUri, null, null) > 0
                }.getOrDefault(false)
                if (directDeleted && verifyUriDeleted(context, track.contentUri)) {
                    return@withContext DeleteMediaOutcome.Deleted
                }
            }
            return@withContext runCatching {
                val pendingIntent = MediaStore.createDeleteRequest(
                    context.contentResolver,
                    listOf(track.contentUri)
                )
                DeleteMediaOutcome.NeedsIntentSenderApproval(pendingIntent.intentSender)
            }.getOrElse { err ->
                DeleteMediaOutcome.Failed(
                    err.localizedMessage ?: "No se pudo solicitar la eliminación del archivo al sistema."
                )
            }
        }

        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            return@withContext try {
                val rows = context.contentResolver.delete(track.contentUri, null, null)
                if (rows > 0 && verifyUriDeleted(context, track.contentUri)) {
                    DeleteMediaOutcome.Deleted
                } else if (verifyUriDeleted(context, track.contentUri)) {
                    DeleteMediaOutcome.Deleted
                } else {
                    DeleteMediaOutcome.Failed("El sistema no pudo eliminar el archivo de audio.")
                }
            } catch (rse: RecoverableSecurityException) {
                DeleteMediaOutcome.NeedsIntentSenderApproval(rse.userAction.actionIntent.intentSender)
            } catch (t: Throwable) {
                DeleteMediaOutcome.Failed(t.localizedMessage ?: "Error al eliminar el archivo de audio.")
            }
        }

        // Android 8.0 – 9.0 (API 26–28)
        val hasWrite = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasWrite) {
            return@withContext DeleteMediaOutcome.NeedsLegacyWritePermission
        }

        return@withContext try {
            val rows = context.contentResolver.delete(track.contentUri, null, null)
            var fileGone = true
            if (track.filePath.isNotBlank()) {
                val diskFile = File(track.filePath)
                if (diskFile.exists()) {
                    fileGone = diskFile.delete()
                }
                MediaScannerConnection.scanFile(context, arrayOf(track.filePath), null, null)
            }
            if ((rows > 0 || fileGone) && verifyUriDeleted(context, track.contentUri)) {
                DeleteMediaOutcome.Deleted
            } else {
                DeleteMediaOutcome.Failed("No fue posible eliminar el archivo físico del dispositivo.")
            }
        } catch (t: Throwable) {
            DeleteMediaOutcome.Failed(t.localizedMessage ?: "Error al eliminar el archivo de audio.")
        }
    }

    suspend fun verifyUriDeleted(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val stillPresent = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(MediaStore.MediaColumns._ID),
                null,
                null,
                null
            )?.use { cursor ->
                cursor.moveToFirst()
            } ?: false
        }.getOrDefault(false)
        !stillPresent
    }

    suspend fun attemptBatchPermanentAudioDelete(
        context: Context,
        tracks: List<AudioTrack>
    ): BatchDeleteOutcome = withContext(Dispatchers.IO) {
        if (tracks.isEmpty()) return@withContext BatchDeleteOutcome.Completed(emptyList(), emptyList())

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (canManageMediaSilently(context)) {
                val deleted = mutableListOf<AudioTrack>()
                val failed = mutableListOf<AudioTrack>()
                tracks.forEach { track ->
                    val ok = runCatching {
                        context.contentResolver.delete(track.contentUri, null, null) > 0
                    }.getOrDefault(false) && verifyUriDeleted(context, track.contentUri)
                    if (ok) deleted.add(track) else failed.add(track)
                }
                if (failed.isEmpty()) {
                    return@withContext BatchDeleteOutcome.Completed(deleted, emptyList())
                }
                return@withContext runCatching {
                    val pendingIntent = MediaStore.createDeleteRequest(
                        context.contentResolver,
                        failed.map { it.contentUri }
                    )
                    BatchDeleteOutcome.NeedsIntentSenderApproval(
                        intentSender = pendingIntent.intentSender,
                        alreadyDeleted = deleted,
                        pendingTracks = failed
                    )
                }.getOrElse { err ->
                    if (deleted.isNotEmpty()) {
                        BatchDeleteOutcome.Completed(deleted, failed)
                    } else {
                        BatchDeleteOutcome.Failed(
                            err.localizedMessage ?: "No se pudo solicitar la eliminación al sistema."
                        )
                    }
                }
            }

            return@withContext runCatching {
                val pendingIntent = MediaStore.createDeleteRequest(
                    context.contentResolver,
                    tracks.map { it.contentUri }
                )
                BatchDeleteOutcome.NeedsIntentSenderApproval(
                    intentSender = pendingIntent.intentSender,
                    alreadyDeleted = emptyList(),
                    pendingTracks = tracks
                )
            }.getOrElse { err ->
                BatchDeleteOutcome.Failed(
                    err.localizedMessage ?: "No se pudo solicitar la eliminación al sistema."
                )
            }
        }

        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            val deleted = mutableListOf<AudioTrack>()
            val remaining = mutableListOf<AudioTrack>()
            for (index in tracks.indices) {
                val track = tracks[index]
                try {
                    val rows = context.contentResolver.delete(track.contentUri, null, null)
                    if (rows > 0 && verifyUriDeleted(context, track.contentUri)) {
                        deleted.add(track)
                    } else if (verifyUriDeleted(context, track.contentUri)) {
                        deleted.add(track)
                    } else {
                        remaining.add(track)
                    }
                } catch (rse: RecoverableSecurityException) {
                    val pendingAfterThis = tracks.subList(index, tracks.size)
                    return@withContext BatchDeleteOutcome.NeedsIntentSenderApproval(
                        intentSender = rse.userAction.actionIntent.intentSender,
                        alreadyDeleted = deleted,
                        pendingTracks = pendingAfterThis
                    )
                } catch (_: Throwable) {
                    remaining.add(track)
                }
            }
            return@withContext BatchDeleteOutcome.Completed(deleted, remaining)
        }

        // Android 8.0 – 9.0 (API 26–28)
        val hasWrite = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasWrite) {
            return@withContext BatchDeleteOutcome.NeedsLegacyWritePermission(tracks)
        }

        val deleted = mutableListOf<AudioTrack>()
        val failed = mutableListOf<AudioTrack>()
        val pathsToScan = mutableListOf<String>()
        tracks.forEach { track ->
            val ok = try {
                val rows = context.contentResolver.delete(track.contentUri, null, null)
                var fileGone = true
                if (track.filePath.isNotBlank()) {
                    val diskFile = File(track.filePath)
                    if (diskFile.exists()) {
                        fileGone = diskFile.delete()
                    }
                    pathsToScan.add(track.filePath)
                }
                (rows > 0 || fileGone) && verifyUriDeleted(context, track.contentUri)
            } catch (_: Throwable) {
                false
            }
            if (ok) deleted.add(track) else failed.add(track)
        }
        if (pathsToScan.isNotEmpty()) {
            MediaScannerConnection.scanFile(context, pathsToScan.toTypedArray(), null, null)
        }
        BatchDeleteOutcome.Completed(deleted, failed)
    }
}

sealed class BatchDeleteOutcome {
    data class Completed(
        val deleted: List<AudioTrack>,
        val failed: List<AudioTrack>
    ) : BatchDeleteOutcome()

    data class NeedsIntentSenderApproval(
        val intentSender: IntentSender,
        val alreadyDeleted: List<AudioTrack>,
        val pendingTracks: List<AudioTrack>
    ) : BatchDeleteOutcome()

    data class NeedsLegacyWritePermission(
        val tracks: List<AudioTrack>
    ) : BatchDeleteOutcome()

    data class Failed(val message: String) : BatchDeleteOutcome()
}
