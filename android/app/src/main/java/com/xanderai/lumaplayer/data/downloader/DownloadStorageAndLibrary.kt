package com.xanderai.lumaplayer.data.downloader

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import com.xanderai.lumaplayer.data.repository.LumaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

/**
 * Modular format conversion contract.
 * Stock Android does not ship an MP3 encoder (LAME/FFmpeg); we never fake MP3 conversion
 * by renaming another container extension.
 */
interface AudioFormatConverter {
    val isMp3TranscodingAvailable: Boolean
    val statusNote: String
}

class AndroidNativeFormatConverter : AudioFormatConverter {
    override val isMp3TranscodingAvailable: Boolean = false
    override val statusNote: String =
        "Android no incluye codificador MP3 nativo; solo se guardan archivos MP3 reales entregados por la fuente."
}

data class DownloadWriteHandle(
    val fileName: String,
    val outputStream: OutputStream,
    val contentUri: Uri? = null,
    val file: File? = null,
    val isPendingMediaStore: Boolean = false,
    val storageLabel: String
)

class DownloadStorageManager(private val context: Context) {

    fun persistTreePermission(treeUri: Uri): String {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching {
            context.contentResolver.takePersistableUriPermission(treeUri, flags)
        }
        return resolveTreeLabel(treeUri)
    }

    fun resolveTreeLabel(treeUri: Uri): String {
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull().orEmpty()
        val tail = docId.substringAfter(':', docId).substringAfterLast('/').trim()
        return if (tail.isNotBlank()) "Carpeta: $tail" else "Carpeta seleccionada"
    }

    fun openWriteHandle(
        baseTitle: String,
        format: DownloadFormat,
        mimeType: String,
        customTreeUri: String?
    ): DownloadWriteHandle {
        val safeBase = sanitizeDownloadBaseName(baseTitle)
        val fileName = "$safeBase.${format.extension}"
        val effectiveMime = mimeType.ifBlank { format.defaultMimeType }

        // 1. User-selected SAF folder (if configured and writable)
        if (!customTreeUri.isNullOrBlank()) {
            val tree = runCatching { Uri.parse(customTreeUri) }.getOrNull()
            if (tree != null) {
                val created = runCatching {
                    val docId = DocumentsContract.getTreeDocumentId(tree)
                    val parentUri = DocumentsContract.buildDocumentUriUsingTree(tree, docId)
                    val docUri = DocumentsContract.createDocument(
                        context.contentResolver,
                        parentUri,
                        effectiveMime,
                        fileName
                    ) ?: return@runCatching null
                    val stream = context.contentResolver.openOutputStream(docUri, "w")
                        ?: run {
                            runCatching { DocumentsContract.deleteDocument(context.contentResolver, docUri) }
                            return@runCatching null
                        }
                    DownloadWriteHandle(
                        fileName = fileName,
                        outputStream = stream,
                        contentUri = docUri,
                        storageLabel = resolveTreeLabel(tree)
                    )
                }.getOrNull()
                if (created != null) return created
            }
        }

        // 2. Android 10+ Scoped Storage MediaStore (IS_PENDING = 1 while writing)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val (collection, relativeDir, label) = if (format.isAudio) {
                Triple(
                    MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                    "${Environment.DIRECTORY_MUSIC}/Aureo Downloads",
                    "Music/Aureo Downloads"
                )
            } else {
                Triple(
                    MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                    "${Environment.DIRECTORY_MOVIES}/Aureo Downloads",
                    "Movies/Aureo Downloads"
                )
            }
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, effectiveMime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
                if (format.isAudio) {
                    put(MediaStore.Audio.Media.TITLE, baseTitle.take(120))
                    put(MediaStore.Audio.Media.IS_MUSIC, 1)
                } else {
                    put(MediaStore.Video.Media.TITLE, baseTitle.take(120))
                }
            }
            val itemUri = context.contentResolver.insert(collection, values)
                ?: throw IllegalStateException("No se pudo crear el archivo en $label.")
            val stream = context.contentResolver.openOutputStream(itemUri, "w")
                ?: run {
                    runCatching { context.contentResolver.delete(itemUri, null, null) }
                    throw IllegalStateException("No se pudo abrir el archivo para escritura en $label.")
                }
            return DownloadWriteHandle(
                fileName = fileName,
                outputStream = stream,
                contentUri = itemUri,
                isPendingMediaStore = true,
                storageLabel = label
            )
        }

        // 3. Android 8–9 fallback inside app-specific public media folder (no extra permission risk)
        val dirType = if (format.isAudio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES
        val baseDir = context.getExternalFilesDir(dirType) ?: context.filesDir
        val targetDir = File(baseDir, "Aureo Downloads").apply { mkdirs() }
        val uniqueFile = resolveUniqueFile(targetDir, safeBase, format.extension)
        val stream = FileOutputStream(uniqueFile)
        return DownloadWriteHandle(
            fileName = uniqueFile.name,
            outputStream = stream,
            file = uniqueFile,
            storageLabel = "Aureo Downloads"
        )
    }

    fun finalizeWriteHandle(handle: DownloadWriteHandle, totalBytes: Long) {
        runCatching { handle.outputStream.flush() }
        runCatching { handle.outputStream.close() }
        if (handle.isPendingMediaStore && handle.contentUri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
                if (totalBytes > 0L) {
                    put(MediaStore.MediaColumns.SIZE, totalBytes)
                }
            }
            runCatching { context.contentResolver.update(handle.contentUri, values, null, null) }
        }
    }

    fun abortAndCleanup(handle: DownloadWriteHandle) {
        runCatching { handle.outputStream.close() }
        if (handle.contentUri != null) {
            if (handle.isPendingMediaStore) {
                runCatching { context.contentResolver.delete(handle.contentUri, null, null) }
            } else {
                runCatching { DocumentsContract.deleteDocument(context.contentResolver, handle.contentUri) }
            }
        }
        handle.file?.let { f ->
            if (f.exists()) runCatching { f.delete() }
        }
    }

    private fun resolveUniqueFile(dir: File, baseName: String, ext: String): File {
        var candidate = File(dir, "$baseName.$ext")
        var counter = 1
        while (candidate.exists() && counter < 200) {
            candidate = File(dir, "$baseName ($counter).$ext")
            counter++
        }
        return candidate
    }
}

class DownloadLibraryImporter(
    private val context: Context,
    private val repository: LumaRepository
) {
    fun isDuplicateInLibrary(title: String, format: DownloadFormat, expectedSizeBytes: Long?): Boolean {
        val cleanTitle = title.trim().lowercase()
        if (cleanTitle.isBlank()) return false
        return if (format.isAudio) {
            repository.audioTracks.value.any { track ->
                val sameTitle = track.title.trim().lowercase() == cleanTitle
                val sameSize = expectedSizeBytes != null && expectedSizeBytes > 0L && track.sizeBytes == expectedSizeBytes
                sameTitle && (sameSize || expectedSizeBytes == null)
            }
        } else {
            repository.videos.value.any { video ->
                val sameTitle = video.title.trim().lowercase() == cleanTitle
                val sameSize = expectedSizeBytes != null && expectedSizeBytes > 0L && video.sizeBytes == expectedSizeBytes
                sameTitle && (sameSize || expectedSizeBytes == null)
            }
        }
    }

    suspend fun importCompletedDownload(
        handle: DownloadWriteHandle,
        format: DownloadFormat,
        title: String,
        author: String
    ): Boolean = withContext(Dispatchers.IO) {
        val filePath = handle.file?.absolutePath
        if (!filePath.isNullOrBlank()) {
            runCatching {
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(filePath),
                    arrayOf(format.defaultMimeType),
                    null
                )
            }
        }

        // Refresh Aureo Player library so MediaStore picks up the newly finalized file
        runCatching { repository.refreshLibrary() }

        // Apply clean metadata override when author is known for audio tracks
        if (format.isAudio && (title.isNotBlank() || author.isNotBlank())) {
            val matchedTrack = handle.contentUri?.let { uri ->
                val uriStr = uri.toString()
                repository.audioTracks.value.firstOrNull { it.contentUri.toString() == uriStr }
            } ?: repository.audioTracks.value.firstOrNull {
                !filePath.isNullOrBlank() && it.filePath == filePath
            }
            if (matchedTrack != null && author.isNotBlank()) {
                runCatching {
                    repository.updateTrackMetadata(
                        track = matchedTrack,
                        newTitle = title.ifBlank { matchedTrack.title },
                        newArtist = author,
                        newAlbum = "Aureo Downloads"
                    )
                }
            }
        }
        true
    }
}
