package com.xanderai.lumaplayer.data.converter

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.StatFs
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import de.sciss.jump3r.mp3.Main
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

data class VideoAudioProbe(
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val hasAudioTrack: Boolean,
    val audioMime: String,
    val sampleRate: Int,
    val channelCount: Int,
    val bitrateBps: Int,
    val errorReason: String? = null
)

sealed class Mp3ConversionResult {
    data class Success(
        val outputUri: Uri,
        val fileName: String,
        val outputBytes: Long,
        val durationMs: Long,
        val bitrateKbps: Int,
        val sampleRate: Int,
        val channels: Int
    ) : Mp3ConversionResult()

    data class Failure(val reason: String) : Mp3ConversionResult()
    data object Cancelled : Mp3ConversionResult()
}

data class Mp3ConversionProgress(
    val phase: String,
    val fraction: Float
)

/**
 * Local offline MP4/video -> real playable MP3 converter.
 * Pipeline:
 * 1) Inspect container & locate audio track via MediaExtractor.
 * 2) Decode ANY Android-supported audio codec (AAC, Opus, Vorbis, FLAC, PCM, AMR, MP3, etc.)
 *    to 16-bit little-endian PCM inside a temporary RIFF/WAV file using MediaCodec.
 * 3) Encode the PCM WAV to a real playable MP3 using pure-Java LAME port (de.sciss:jump3r).
 * 4) Stream the resulting MP3 into the user-selected SAF Uri and remove all temporary files.
 *
 * Strictly offline and off-main-thread. Cleans up partial SAF output on cancellation or error.
 */
object Mp4ToMp3Converter {

    private const val DECODER_TIMEOUT_US = 10_000L
    private const val WAV_HEADER_BYTES = 44L
    private const val MIN_FREE_SPACE_BYTES = 24L * 1024L * 1024L

    val SUPPORTED_BITRATES_KBPS = listOf(128, 192, 256, 320)

    suspend fun probeVideoAudio(context: Context, uri: Uri): VideoAudioProbe = withContext(Dispatchers.IO) {
        val displayName = resolveDisplayName(context, uri)
        val sizeBytes = resolveFileSize(context, uri)
        var durationMs = 0L

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
        } catch (_: Throwable) {
            // Fall through to MediaExtractor for definitive validation
        } finally {
            runCatching { retriever.release() }
        }

        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, uri, null)
            var audioIndex = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioIndex = i
                    audioFormat = format
                    break
                }
            }

            if (audioIndex < 0 || audioFormat == null) {
                return@withContext VideoAudioProbe(
                    uri = uri,
                    displayName = displayName,
                    sizeBytes = sizeBytes,
                    durationMs = durationMs,
                    hasAudioTrack = false,
                    audioMime = "",
                    sampleRate = 0,
                    channelCount = 0,
                    bitrateBps = 0,
                    errorReason = "El archivo no contiene ninguna pista de audio."
                )
            }

            val mime = audioFormat.getString(MediaFormat.KEY_MIME).orEmpty()
            val sampleRate = if (audioFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                audioFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            } else 44_100
            val channels = if (audioFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                audioFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            } else 2
            val bitrate = if (audioFormat.containsKey(MediaFormat.KEY_BIT_RATE)) {
                audioFormat.getInteger(MediaFormat.KEY_BIT_RATE)
            } else 0
            if (durationMs <= 0L && audioFormat.containsKey(MediaFormat.KEY_DURATION)) {
                durationMs = audioFormat.getLong(MediaFormat.KEY_DURATION) / 1_000L
            }

            VideoAudioProbe(
                uri = uri,
                displayName = displayName,
                sizeBytes = sizeBytes,
                durationMs = durationMs,
                hasAudioTrack = true,
                audioMime = mime,
                sampleRate = sampleRate,
                channelCount = channels,
                bitrateBps = bitrate
            )
        } catch (t: Throwable) {
            VideoAudioProbe(
                uri = uri,
                displayName = displayName,
                sizeBytes = sizeBytes,
                durationMs = durationMs,
                hasAudioTrack = false,
                audioMime = "",
                sampleRate = 0,
                channelCount = 0,
                bitrateBps = 0,
                errorReason = "No se pudo leer el archivo multimedia: ${t.message ?: "formato dañado o no compatible"}."
            )
        } finally {
            runCatching { extractor.release() }
        }
    }

    suspend fun convertToMp3(
        context: Context,
        sourceUri: Uri,
        destinationUri: Uri,
        outputFileName: String,
        bitrateKbps: Int = 192,
        onProgress: (Mp3ConversionProgress) -> Unit
    ): Mp3ConversionResult = withContext(Dispatchers.IO) {
        val safeBitrate = if (bitrateKbps in SUPPORTED_BITRATES_KBPS) bitrateKbps else 192
        val cacheDir = File(context.cacheDir, "mp4_to_mp3_tmp").apply { mkdirs() }
        val token = System.currentTimeMillis()
        val tempWav = File(cacheDir, "decoded_$token.wav")
        val tempMp3 = File(cacheDir, "encoded_$token.mp3")

        try {
            coroutineContext.ensureActive()
            onProgress(Mp3ConversionProgress("Analizando pista de audio…", 0.04f))

            val probe = probeVideoAudio(context, sourceUri)
            if (!probe.hasAudioTrack) {
                return@withContext Mp3ConversionResult.Failure(
                    probe.errorReason ?: "El vídeo no contiene pista de audio."
                )
            }

            val availableBytes = runCatching {
                val stat = StatFs(cacheDir.absolutePath)
                stat.availableBytes
            }.getOrDefault(Long.MAX_VALUE)

            // Estimate uncompressed 16-bit PCM size conservatively if duration is known
            val estimatedPcmBytes = if (probe.durationMs > 0L) {
                (probe.durationMs / 1000.0 * probe.sampleRate.coerceAtLeast(8000) * probe.channelCount.coerceIn(1, 2) * 2.0).toLong()
            } else {
                MIN_FREE_SPACE_BYTES
            }
            val neededBytes = maxOf(MIN_FREE_SPACE_BYTES, estimatedPcmBytes + 16L * 1024L * 1024L)
            if (availableBytes < neededBytes) {
                val neededMb = neededBytes / (1024L * 1024L)
                return@withContext Mp3ConversionResult.Failure(
                    "Espacio insuficiente en caché temporal. Se requieren al menos ${neededMb} MB libres."
                )
            }

            coroutineContext.ensureActive()
            onProgress(Mp3ConversionProgress("Decodificando audio (${formatMimeLabel(probe.audioMime)})…", 0.10f))

            val decodedInfo = decodeAudioTrackToWav(
                context = context,
                sourceUri = sourceUri,
                outputWav = tempWav,
                expectedDurationMs = probe.durationMs,
                onDecodeFraction = { frac ->
                    onProgress(
                        Mp3ConversionProgress(
                            phase = "Decodificando audio (${(frac * 100).toInt()}%)…",
                            fraction = 0.10f + frac.coerceIn(0f, 1f) * 0.48f
                        )
                    )
                }
            )

            if (!tempWav.exists() || tempWav.length() <= WAV_HEADER_BYTES) {
                return@withContext Mp3ConversionResult.Failure(
                    "No se pudo decodificar audio válido del archivo seleccionado."
                )
            }

            coroutineContext.ensureActive()
            onProgress(Mp3ConversionProgress("Codificando a MP3 ($safeBitrate kbps)…", 0.62f))

            encodeWavToMp3(
                inputWav = tempWav,
                outputMp3 = tempMp3,
                bitrateKbps = safeBitrate
            )

            if (!tempMp3.exists() || tempMp3.length() <= 128L) {
                return@withContext Mp3ConversionResult.Failure(
                    "El codificador MP3 no generó un archivo de salida válido."
                )
            }

            coroutineContext.ensureActive()
            onProgress(Mp3ConversionProgress("Guardando archivo MP3…", 0.88f))

            val writtenBytes = copyFileToUri(context, tempMp3, destinationUri)
            if (writtenBytes <= 128L) {
                deleteSafOutputSafely(context, destinationUri)
                return@withContext Mp3ConversionResult.Failure(
                    "No se pudo guardar el archivo MP3 en la ubicación seleccionada."
                )
            }

            onProgress(Mp3ConversionProgress("Conversión completada", 1f))

            Mp3ConversionResult.Success(
                outputUri = destinationUri,
                fileName = ensureMp3Extension(outputFileName),
                outputBytes = writtenBytes,
                durationMs = decodedInfo.durationMs.takeIf { it > 0L } ?: probe.durationMs,
                bitrateKbps = safeBitrate,
                sampleRate = decodedInfo.sampleRate,
                channels = decodedInfo.channels
            )
        } catch (_: CancellationException) {
            deleteSafOutputSafely(context, destinationUri)
            Mp3ConversionResult.Cancelled
        } catch (t: Throwable) {
            deleteSafOutputSafely(context, destinationUri)
            val msg = t.message?.takeIf { it.isNotBlank() } ?: "Error inesperado durante la conversión."
            Mp3ConversionResult.Failure(msg)
        } finally {
            runCatching { tempWav.delete() }
            runCatching { tempMp3.delete() }
        }
    }

    private data class DecodedAudioInfo(
        val sampleRate: Int,
        val channels: Int,
        val durationMs: Long
    )

    private suspend fun decodeAudioTrackToWav(
        context: Context,
        sourceUri: Uri,
        outputWav: File,
        expectedDurationMs: Long,
        onDecodeFraction: (Float) -> Unit
    ): DecodedAudioInfo {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        var pcmBytesWritten = 0L
        var outSampleRate = 44_100
        var outChannels = 2
        var lastPresentationUs = 0L

        try {
            extractor.setDataSource(context, sourceUri, null)
            var audioIndex = -1
            var inputFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioIndex = i
                    inputFormat = fmt
                    break
                }
            }
            if (audioIndex < 0 || inputFormat == null) {
                throw IllegalStateException("El archivo no contiene pista de audio.")
            }

            val mime = inputFormat.getString(MediaFormat.KEY_MIME)
                ?: throw IllegalStateException("Formato de audio desconocido.")
            extractor.selectTrack(audioIndex)

            if (inputFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                outSampleRate = inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceIn(8_000, 48_000)
            }
            if (inputFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                outChannels = inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 2)
            }

            codec = runCatching { MediaCodec.createDecoderByType(mime) }.getOrElse {
                throw IllegalStateException("Códec de audio no compatible en este dispositivo: $mime")
            }
            codec.configure(inputFormat, null, null, 0)
            codec.start()

            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var lastReportedPct = -1

            val totalUs = if (expectedDurationMs > 0L) {
                expectedDurationMs * 1_000L
            } else if (inputFormat.containsKey(MediaFormat.KEY_DURATION)) {
                inputFormat.getLong(MediaFormat.KEY_DURATION)
            } else {
                0L
            }

            BufferedOutputStream(FileOutputStream(outputWav), 64 * 1024).use { bos ->
                // Placeholder 44-byte RIFF/WAVE header, patched once total PCM length is known
                bos.write(ByteArray(WAV_HEADER_BYTES.toInt()))

                var tempReadBuf = ByteArray(16 * 1024)
                var pcmEncoding = android.media.AudioFormat.ENCODING_PCM_16BIT

                while (!outputDone) {
                    coroutineContext.ensureActive()

                    if (!inputDone) {
                        val inIdx = codec.dequeueInputBuffer(DECODER_TIMEOUT_US)
                        if (inIdx >= 0) {
                            val inBuf = codec.getInputBuffer(inIdx)
                            if (inBuf != null) {
                                inBuf.clear()
                                val sampleSize = extractor.readSampleData(inBuf, 0)
                                if (sampleSize < 0) {
                                    codec.queueInputBuffer(
                                        inIdx,
                                        0,
                                        0,
                                        0L,
                                        MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                    )
                                    inputDone = true
                                } else {
                                    val pts = extractor.sampleTime.coerceAtLeast(0L)
                                    codec.queueInputBuffer(inIdx, 0, sampleSize, pts, 0)
                                    extractor.advance()
                                }
                            }
                        }
                    }

                    val outIdx = codec.dequeueOutputBuffer(bufferInfo, DECODER_TIMEOUT_US)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val fmt = codec.outputFormat
                            if (fmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                                outSampleRate = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8_000)
                            }
                            if (fmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                                outChannels = fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                            }
                            if (fmt.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                                pcmEncoding = fmt.getInteger(MediaFormat.KEY_PCM_ENCODING)
                            }
                        }
                        outIdx >= 0 -> {
                            val outBuf = codec.getOutputBuffer(outIdx)
                            if (outBuf != null && bufferInfo.size > 0) {
                                outBuf.position(bufferInfo.offset)
                                outBuf.limit(bufferInfo.offset + bufferInfo.size)
                                if (tempReadBuf.size < bufferInfo.size) {
                                    tempReadBuf = ByteArray(bufferInfo.size)
                                }
                                outBuf.get(tempReadBuf, 0, bufferInfo.size)

                                val converted = normalizePcmTo16BitMaxStereo(
                                    raw = tempReadBuf,
                                    length = bufferInfo.size,
                                    pcmEncoding = pcmEncoding,
                                    channels = outChannels
                                )
                                bos.write(converted)
                                pcmBytesWritten += converted.size.toLong()

                                if (bufferInfo.presentationTimeUs > lastPresentationUs) {
                                    lastPresentationUs = bufferInfo.presentationTimeUs
                                }
                                if (totalUs > 0L) {
                                    val frac = (lastPresentationUs.toFloat() / totalUs.toFloat()).coerceIn(0f, 1f)
                                    val pct = (frac * 100f).toInt()
                                    if (pct != lastReportedPct) {
                                        lastReportedPct = pct
                                        onDecodeFraction(frac)
                                    }
                                }
                            }
                            codec.releaseOutputBuffer(outIdx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                outputDone = true
                            }
                        }
                    }
                }
                bos.flush()
            }

            val finalChannels = outChannels.coerceIn(1, 2)
            writeWavHeader(
                wavFile = outputWav,
                pcmDataSize = pcmBytesWritten,
                sampleRate = outSampleRate,
                channels = finalChannels
            )

            return DecodedAudioInfo(
                sampleRate = outSampleRate,
                channels = finalChannels,
                durationMs = (lastPresentationUs / 1_000L).coerceAtLeast(0L)
            )
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
        }
    }

    /**
     * Ensures LAME receives standard signed 16-bit little-endian PCM with 1 or 2 channels.
     * Handles float PCM (common on newer decoders) and downmixes >2 channels cleanly to stereo.
     */
    private fun normalizePcmTo16BitMaxStereo(
        raw: ByteArray,
        length: Int,
        pcmEncoding: Int,
        channels: Int
    ): ByteArray {
        val safeChannels = channels.coerceAtLeast(1)
        val isFloat = pcmEncoding == android.media.AudioFormat.ENCODING_PCM_FLOAT
        if (!isFloat && safeChannels <= 2) {
            return raw.copyOf(length)
        }
        val targetChannels = if (safeChannels >= 2) 2 else 1
        if (isFloat) {
            val floatBuf = ByteBuffer.wrap(raw, 0, length).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
            val totalFloats = length / 4
            val frames = totalFloats / safeChannels
            val out = ByteBuffer.allocate(frames * targetChannels * 2).order(ByteOrder.LITTLE_ENDIAN)
            for (f in 0 until frames) {
                val base = f * safeChannels
                if (targetChannels == 1) {
                    val v = (floatBuf.get(base).coerceIn(-1f, 1f) * 32767f).toInt().toShort()
                    out.putShort(v)
                } else {
                    val l = (floatBuf.get(base).coerceIn(-1f, 1f) * 32767f).toInt().toShort()
                    val r = (floatBuf.get(base + 1).coerceIn(-1f, 1f) * 32767f).toInt().toShort()
                    out.putShort(l)
                    out.putShort(r)
                }
            }
            return out.array()
        } else {
            // Downmix multi-channel 16-bit PCM (>2 ch) to stereo (first two channels)
            val shortBuf = ByteBuffer.wrap(raw, 0, length).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
            val totalShorts = length / 2
            val frames = totalShorts / safeChannels
            val out = ByteBuffer.allocate(frames * 2 * 2).order(ByteOrder.LITTLE_ENDIAN)
            for (f in 0 until frames) {
                val base = f * safeChannels
                out.putShort(shortBuf.get(base))
                out.putShort(shortBuf.get(base + 1))
            }
            return out.array()
        }
    }

    private fun writeWavHeader(
        wavFile: File,
        pcmDataSize: Long,
        sampleRate: Int,
        channels: Int
    ) {
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val totalDataLen = pcmDataSize + 36L

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put('R'.code.toByte()); put('I'.code.toByte()); put('F'.code.toByte()); put('F'.code.toByte())
            putInt(totalDataLen.toInt())
            put('W'.code.toByte()); put('A'.code.toByte()); put('V'.code.toByte()); put('E'.code.toByte())
            put('f'.code.toByte()); put('m'.code.toByte()); put('t'.code.toByte()); put(' '.code.toByte())
            putInt(16) // PCM chunk size
            putShort(1) // AudioFormat = PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put('d'.code.toByte()); put('a'.code.toByte()); put('t'.code.toByte()); put('a'.code.toByte())
            putInt(pcmDataSize.toInt())
        }.array()

        RandomAccessFile(wavFile, "rw").use { raf ->
            raf.seek(0L)
            raf.write(header)
        }
    }

    private fun encodeWavToMp3(
        inputWav: File,
        outputMp3: File,
        bitrateKbps: Int
    ) {
        val args = arrayOf(
            "-b", bitrateKbps.toString(),
            "-q", "2",
            "--nohist",
            inputWav.absolutePath,
            outputMp3.absolutePath
        )
        val encoder = Main()
        encoder.run(args)
    }

    private fun copyFileToUri(context: Context, sourceFile: File, targetUri: Uri): Long {
        var total = 0L
        context.contentResolver.openOutputStream(targetUri, "w")?.use { rawOut ->
            BufferedOutputStream(rawOut, 64 * 1024).use { out ->
                FileInputStream(sourceFile).use { input ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        out.write(buf, 0, read)
                        total += read.toLong()
                    }
                }
                out.flush()
            }
        } ?: throw IllegalStateException("No se pudo abrir la ubicación de destino.")
        return total
    }

    private fun deleteSafOutputSafely(context: Context, uri: Uri) {
        runCatching {
            DocumentsContract.deleteDocument(context.contentResolver, uri)
        }
    }

    fun ensureMp3Extension(rawName: String): String {
        val trimmed = rawName.trim()
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .ifBlank { "audio_convertido" }
        return if (trimmed.endsWith(".mp3", ignoreCase = true)) {
            trimmed
        } else {
            "$trimmed.mp3"
        }
    }

    fun suggestBaseName(videoDisplayName: String): String {
        val noExt = videoDisplayName.substringBeforeLast('.').trim()
        return noExt
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .ifBlank { "audio_aureo" }
    }

    fun formatMimeLabel(mime: String): String = when {
        mime.contains("mp4a", true) || mime.contains("aac", true) -> "AAC"
        mime.contains("opus", true) -> "Opus"
        mime.contains("vorbis", true) -> "Vorbis"
        mime.contains("flac", true) -> "FLAC"
        mime.contains("mpeg", true) || mime.contains("mp3", true) -> "MP3"
        mime.contains("amr", true) -> "AMR"
        mime.contains("raw", true) || mime.contains("pcm", true) -> "PCM"
        mime.isBlank() -> "Desconocido"
        else -> mime.substringAfter('/').uppercase()
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = c.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "video.mp4" } ?: "video.mp4"
    }

    private fun resolveFileSize(context: Context, uri: Uri): Long {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0) c.getLong(idx) else 0L
                } else 0L
            } ?: 0L
        }.getOrDefault(0L)
    }
}
