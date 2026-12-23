package com.xanderai.lumaplayer.data.downloader

import android.content.Context
import android.net.Uri
import com.xanderai.lumaplayer.data.repository.LumaRepository
import com.xanderai.lumaplayer.data.youtube.YouTubeApiService
import com.xanderai.lumaplayer.data.youtube.YouTubeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.ArrayDeque
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

/**
 * Single app-scoped coordinator for Aureo Downloader.
 * Owned by LumaApplication so downloads continue smoothly when navigating away.
 */
class AureoDownloaderManager(
    context: Context,
    private val repository: LumaRepository,
    youTubeRepository: YouTubeRepository,
    youTubeApiService: YouTubeApiService
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .callTimeout(0, TimeUnit.MILLISECONDS) // allow long media downloads
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val store = DownloaderStore(context)
    private val storageManager = DownloadStorageManager(context)
    private val libraryImporter = DownloadLibraryImporter(context, repository)
    val formatConverter: AudioFormatConverter = AndroidNativeFormatConverter()

    private val adapters: List<DownloaderPlatformAdapter> = listOf(
        YouTubeDownloaderAdapter(
            httpClient = httpClient,
            youTubeRepository = youTubeRepository,
            youTubeApiService = youTubeApiService
        ),
        DirectMediaDownloaderAdapter(httpClient = httpClient)
    )

    private data class QueuedDownload(
        val record: DownloadTaskRecord,
        val media: AnalyzedMedia,
        val option: DownloadOption
    )

    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val activeCalls = ConcurrentHashMap<String, Call>()
    private val queueLock = Any()
    private val pendingQueue = ArrayDeque<QueuedDownload>()
    private val persistLock = Any()

    private val _uiState = MutableStateFlow(
        DownloaderUiState(
            storageConfig = store.loadStorageConfig(),
            tasks = store.loadTasks()
        )
    )
    val uiState: StateFlow<DownloaderUiState> = _uiState.asStateFlow()

    fun updateUrlInput(value: String) {
        _uiState.update { it.copy(urlInput = value, analyzeError = null) }
    }

    fun clearContextNotice() {
        _uiState.update { it.copy(contextNotice = null) }
    }

    fun clearLastActionMessage() {
        _uiState.update { it.copy(lastActionMessage = null) }
    }

    fun prepareFromEntryPoint(url: String?, contextTitle: String?) {
        val cleanUrl = url?.trim().orEmpty()
        val cleanTitle = contextTitle?.trim().orEmpty()
        if (cleanUrl.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    urlInput = cleanUrl,
                    contextNotice = null,
                    analyzeError = null
                )
            }
            analyzeUrl(cleanUrl)
        } else if (cleanTitle.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    contextNotice = "«$cleanTitle» ya se está reproduciendo desde tu biblioteca local. Pega un enlace para analizar otro contenido."
                )
            }
        }
    }

    fun selectOption(optionId: String) {
        _uiState.update { it.copy(selectedOptionId = optionId) }
    }

    fun updateStorageTree(treeUri: Uri) {
        val label = storageManager.persistTreePermission(treeUri)
        val config = DownloadStorageConfig(
            customTreeUri = treeUri.toString(),
            displayLabel = label
        )
        store.saveStorageConfig(config)
        _uiState.update {
            it.copy(
                storageConfig = config,
                lastActionMessage = "Ubicación guardada: $label"
            )
        }
    }

    fun resetStorageToDefault() {
        val config = DownloadStorageConfig()
        store.saveStorageConfig(config)
        _uiState.update {
            it.copy(
                storageConfig = config,
                lastActionMessage = "Se usará la carpeta predeterminada Music/Aureo Downloads y Movies/Aureo Downloads."
            )
        }
    }

    fun analyzeUrl(rawInput: String = _uiState.value.urlInput) {
        val cleanInput = DownloaderUrlParser.extractCandidateUrl(rawInput)
        if (cleanInput.isBlank()) {
            _uiState.update {
                it.copy(
                    analyzeError = "Pega un enlace válido para analizar.",
                    analyzedMedia = null,
                    selectedOptionId = null
                )
            }
            return
        }

        val parsed = DownloaderUrlParser.parse(cleanInput)
        if (parsed == null) {
            _uiState.update {
                it.copy(
                    urlInput = cleanInput,
                    analyzeError = "El texto introducido no parece un enlace web válido (http/https).",
                    analyzedMedia = null,
                    selectedOptionId = null
                )
            }
            return
        }

        val adapter = adapters.firstOrNull { it.canHandle(parsed) }
        if (adapter == null) {
            val message = if (parsed.unsupportedPlatformName != null) {
                "${parsed.unsupportedPlatformName} aún no es compatible en esta versión de Aureo Downloader. Actualmente la primera integración es YouTube (más enlaces directos MP3/MP4)."
            } else {
                "Este tipo de enlace aún no es compatible. Prueba con un enlace de YouTube o un archivo directo MP3/MP4."
            }
            _uiState.update {
                it.copy(
                    urlInput = parsed.normalizedUrl,
                    isAnalyzing = false,
                    analyzeError = message,
                    analyzedMedia = null,
                    selectedOptionId = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                urlInput = parsed.normalizedUrl,
                isAnalyzing = true,
                analyzeError = null,
                analyzedMedia = null,
                selectedOptionId = null,
                lastActionMessage = null
            )
        }

        scope.launch {
            try {
                val analyzed = adapter.analyze(parsed)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analyzedMedia = analyzed,
                        selectedOptionId = analyzed.options.firstOrNull()?.optionId,
                        analyzeError = null
                    )
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Throwable) {
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analyzeError = e.message?.takeIf { m -> m.isNotBlank() }
                            ?: "No se pudo analizar el enlace. Verifica tu conexión e inténtalo de nuevo."
                    )
                }
            }
        }
    }

    fun startSelectedDownload() {
        val state = _uiState.value
        val media = state.analyzedMedia ?: return
        val option = media.options.firstOrNull { it.optionId == state.selectedOptionId }
            ?: media.options.firstOrNull()
            ?: run {
                _uiState.update {
                    it.copy(lastActionMessage = "No hay formatos descargables reales disponibles para este enlace.")
                }
                return
            }

        // Duplicate protection against completed tasks & existing Aureo library
        val existingHistory = state.tasks.firstOrNull {
            it.status == DownloadTaskStatus.COMPLETED &&
                it.sourceUrl == media.canonicalUrl &&
                it.format == option.format
        }
        if (existingHistory != null) {
            _uiState.update {
                it.copy(lastActionMessage = "Este archivo ya fue descargado previamente («${existingHistory.fileName}»).")
            }
            return
        }
        if (libraryImporter.isDuplicateInLibrary(media.title, option.format, option.fileSizeBytes)) {
            _uiState.update {
                it.copy(lastActionMessage = "Ya existe un archivo coincidente en tu biblioteca de Aureo.")
            }
            return
        }

        val taskId = UUID.randomUUID().toString()
        val fileName = "${sanitizeDownloadBaseName(media.title)}.${option.format.extension}"
        val record = DownloadTaskRecord(
            id = taskId,
            sourceUrl = media.canonicalUrl,
            platform = media.platform,
            title = media.title,
            author = media.author,
            thumbnailUrl = media.thumbnailUrl,
            format = option.format,
            qualityLabel = option.qualityLabel,
            fileName = fileName,
            storageLabel = state.storageConfig.displayLabel,
            totalBytes = option.fileSizeBytes ?: -1L,
            status = DownloadTaskStatus.QUEUED
        )

        upsertTask(record)
        _uiState.update { it.copy(lastActionMessage = "Descarga añadida: ${record.fileName}") }
        launchDownloadJob(record, media, option)
    }

    fun retryTask(taskId: String) {
        val existing = _uiState.value.tasks.firstOrNull { it.id == taskId } ?: return
        if (existing.isActive) return
        val reset = existing.copy(
            status = DownloadTaskStatus.QUEUED,
            bytesDownloaded = 0L,
            errorMessage = null,
            updatedAtMs = System.currentTimeMillis()
        )
        upsertTask(reset)

        scope.launch {
            val parsed = DownloaderUrlParser.parse(existing.sourceUrl)
            val adapter = parsed?.let { p -> adapters.firstOrNull { it.canHandle(p) } }
            if (parsed == null || adapter == null) {
                updateTask(taskId) {
                    it.copy(
                        status = DownloadTaskStatus.FAILED,
                        errorMessage = "No se encontró un adaptador compatible para reintentar este enlace."
                    )
                }
                return@launch
            }
            val analyzed = runCatching { adapter.analyze(parsed) }.getOrNull()
            val option = analyzed?.options?.firstOrNull { it.format == existing.format }
                ?: analyzed?.options?.firstOrNull()
            if (analyzed == null || option == null) {
                updateTask(taskId) {
                    it.copy(
                        status = DownloadTaskStatus.FAILED,
                        errorMessage = analyzed?.availabilityMessage
                            ?: "El enlace ya no ofrece un archivo descargable compatible."
                    )
                }
                return@launch
            }
            launchDownloadJob(reset, analyzed, option)
        }
    }

    fun cancelTask(taskId: String) {
        synchronized(queueLock) {
            pendingQueue.removeAll { it.record.id == taskId }
        }
        activeCalls.remove(taskId)?.let { runCatching { it.cancel() } }
        activeJobs.remove(taskId)?.cancel()
        updateTask(taskId, persist = true) {
            if (it.isActive) {
                it.copy(
                    status = DownloadTaskStatus.CANCELLED,
                    errorMessage = null,
                    updatedAtMs = System.currentTimeMillis()
                )
            } else {
                it
            }
        }
        dispatchNextQueuedDownload()
    }

    fun removeTaskFromHistory(taskId: String) {
        synchronized(queueLock) {
            pendingQueue.removeAll { it.record.id == taskId }
        }
        if (activeJobs.containsKey(taskId)) {
            cancelTask(taskId)
        }
        var snapshot: List<DownloadTaskRecord> = emptyList()
        _uiState.update { state ->
            val next = state.tasks.filterNot { it.id == taskId }
            snapshot = next
            state.copy(tasks = next)
        }
        persistTasksAsync(snapshot)
    }

    fun clearFinishedHistory() {
        var snapshot: List<DownloadTaskRecord> = emptyList()
        _uiState.update { state ->
            val next = state.tasks.filter { it.isActive }
            snapshot = next
            state.copy(tasks = next)
        }
        persistTasksAsync(snapshot)
    }

    private fun launchDownloadJob(
        initialRecord: DownloadTaskRecord,
        media: AnalyzedMedia,
        option: DownloadOption
    ) {
        val shouldStartNow = synchronized(queueLock) {
            if (activeJobs.size < MAX_CONCURRENT_DOWNLOADS) {
                true
            } else {
                pendingQueue.addLast(QueuedDownload(initialRecord, media, option))
                false
            }
        }
        if (!shouldStartNow) return

        startDownloadJobNow(initialRecord, media, option)
    }

    private fun dispatchNextQueuedDownload() {
        while (true) {
            val nextItem = synchronized(queueLock) {
                if (activeJobs.size < MAX_CONCURRENT_DOWNLOADS && pendingQueue.isNotEmpty()) {
                    pendingQueue.removeFirst()
                } else null
            } ?: return
            startDownloadJobNow(nextItem.record, nextItem.media, nextItem.option)
        }
    }

    private fun startDownloadJobNow(
        initialRecord: DownloadTaskRecord,
        media: AnalyzedMedia,
        option: DownloadOption
    ) {
        val adapter = adapters.firstOrNull { it.platform == media.platform } ?: run {
            updateTask(initialRecord.id, persist = true) {
                it.copy(
                    status = DownloadTaskStatus.FAILED,
                    errorMessage = "Adaptador de descarga no disponible."
                )
            }
            dispatchNextQueuedDownload()
            return
        }

        val job = scope.launch {
            var writeHandle: DownloadWriteHandle? = null
            var completed = false
            try {
                updateTask(initialRecord.id) {
                    it.copy(status = DownloadTaskStatus.DOWNLOADING, errorMessage = null)
                }

                val stream = adapter.resolveStream(media, option)
                val request = Request.Builder()
                    .url(stream.downloadUrl)
                    .get()
                    .build()

                val call = httpClient.newCall(request)
                activeCalls[initialRecord.id] = call

                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IOException("El servidor rechazó la descarga (HTTP ${response.code}).")
                    }
                    val body = response.body ?: throw IOException("La respuesta no contiene datos descargables.")
                    val contentLength = body.contentLength().takeIf { it > 0L }
                        ?: stream.expectedSizeBytes
                        ?: -1L

                    val storageCfg = _uiState.value.storageConfig
                    val handle = storageManager.openWriteHandle(
                        baseTitle = media.title,
                        format = option.format,
                        mimeType = stream.mimeType,
                        customTreeUri = storageCfg.customTreeUri
                    )
                    writeHandle = handle

                    updateTask(initialRecord.id) {
                        it.copy(
                            fileName = handle.fileName,
                            storageLabel = handle.storageLabel,
                            totalBytes = contentLength
                        )
                    }

                    val buffer = ByteArray(32 * 1024)
                    var bytesReadTotal = 0L
                    var lastEmitMs = 0L
                    var lastPersistMs = System.currentTimeMillis()

                    body.byteStream().use { input ->
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            handle.outputStream.write(buffer, 0, read)
                            bytesReadTotal += read

                            val now = System.currentTimeMillis()
                            if (now - lastEmitMs >= PROGRESS_EMIT_INTERVAL_MS) {
                                lastEmitMs = now
                                val shouldPersist = (now - lastPersistMs) >= PROGRESS_PERSIST_INTERVAL_MS
                                if (shouldPersist) lastPersistMs = now
                                updateTask(initialRecord.id, persist = shouldPersist) {
                                    it.copy(
                                        bytesDownloaded = bytesReadTotal,
                                        totalBytes = contentLength,
                                        updatedAtMs = now
                                    )
                                }
                            }
                        }
                    }

                    updateTask(initialRecord.id) {
                        it.copy(
                            status = DownloadTaskStatus.SAVING,
                            bytesDownloaded = bytesReadTotal,
                            totalBytes = if (contentLength > 0L) contentLength else bytesReadTotal
                        )
                    }

                    storageManager.finalizeWriteHandle(handle, bytesReadTotal)
                    completed = true

                    val imported = libraryImporter.importCompletedDownload(
                        handle = handle,
                        format = option.format,
                        title = media.title,
                        author = media.author
                    )

                    updateTask(initialRecord.id) {
                        it.copy(
                            status = DownloadTaskStatus.COMPLETED,
                            bytesDownloaded = bytesReadTotal,
                            totalBytes = if (contentLength > 0L) contentLength else bytesReadTotal,
                            savedUri = handle.contentUri?.toString(),
                            savedPath = handle.file?.absolutePath,
                            storageLabel = handle.storageLabel,
                            importedToLibrary = imported,
                            errorMessage = null,
                            updatedAtMs = System.currentTimeMillis()
                        )
                    }
                }
            } catch (ce: CancellationException) {
                writeHandle?.let { storageManager.abortAndCleanup(it) }
                updateTask(initialRecord.id) {
                    if (it.status != DownloadTaskStatus.CANCELLED) {
                        it.copy(status = DownloadTaskStatus.CANCELLED, updatedAtMs = System.currentTimeMillis())
                    } else it
                }
                throw ce
            } catch (e: Throwable) {
                if (!completed) {
                    writeHandle?.let { storageManager.abortAndCleanup(it) }
                }
                updateTask(initialRecord.id) {
                    if (it.status == DownloadTaskStatus.CANCELLED) {
                        it
                    } else {
                        it.copy(
                            status = DownloadTaskStatus.FAILED,
                            errorMessage = e.message?.takeIf { m -> m.isNotBlank() }
                                ?: "Error durante la descarga.",
                            updatedAtMs = System.currentTimeMillis()
                        )
                    }
                }
            } finally {
                activeCalls.remove(initialRecord.id)
                activeJobs.remove(initialRecord.id)
                dispatchNextQueuedDownload()
            }
        }

        activeJobs[initialRecord.id] = job
    }

    private fun upsertTask(record: DownloadTaskRecord) {
        var snapshot: List<DownloadTaskRecord> = emptyList()
        _uiState.update { state ->
            val next = listOf(record) + state.tasks.filterNot { it.id == record.id }
            snapshot = next
            state.copy(tasks = next)
        }
        persistTasksAsync(snapshot)
    }

    private fun updateTask(
        taskId: String,
        persist: Boolean = true,
        transform: (DownloadTaskRecord) -> DownloadTaskRecord
    ) {
        var snapshotToPersist: List<DownloadTaskRecord>? = null
        _uiState.update { state ->
            var changed = false
            val next = state.tasks.map { task ->
                if (task.id == taskId) {
                    val updated = transform(task)
                    if (updated != task) changed = true
                    updated
                } else task
            }
            if (changed) {
                if (persist) snapshotToPersist = next
                state.copy(tasks = next)
            } else {
                state
            }
        }
        snapshotToPersist?.let { persistTasksAsync(it) }
    }

    private fun persistTasksAsync(tasks: List<DownloadTaskRecord>) {
        scope.launch {
            synchronized(persistLock) {
                store.saveTasks(tasks)
            }
        }
    }

    private companion object {
        const val MAX_CONCURRENT_DOWNLOADS = 2
        const val PROGRESS_EMIT_INTERVAL_MS = 250L
        const val PROGRESS_PERSIST_INTERVAL_MS = 1500L
    }
}
