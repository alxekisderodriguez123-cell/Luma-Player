package com.xanderai.lumaplayer.data.repository

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import com.xanderai.lumaplayer.data.model.AudioTechnicalInfo
import com.xanderai.lumaplayer.data.model.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.nio.charset.Charset
import java.util.Locale
import kotlin.math.pow

object ReplayGainHelper {
    data class ReplayGainTags(
        val trackGainDb: Float? = null,
        val albumGainDb: Float? = null
    )

    /**
     * Converts ReplayGain dB + user preamp dB into a safe linear volume multiplier.
     * Caps boost safely to avoid clipping/distortion and returns 1.0f if no real tag exists.
     */
    fun computeMultiplier(
        gainDb: Float?,
        preampDb: Float = 0f,
        enabled: Boolean = true
    ): Float {
        if (!enabled || gainDb == null) return 1.0f
        val combinedDb = (gainDb + preampDb).coerceIn(-14f, 3.0f)
        val linear = 10.0.pow(combinedDb.toDouble() / 20.0).toFloat()
        return linear.coerceIn(0.20f, 1.41f)
    }

    fun parseGainDbString(raw: String?): Float? {
        if (raw.isNullOrBlank()) return null
        val match = Regex("""([+-]?\d+(?:[.,]\d+)?)\s*dB?""", RegexOption.IGNORE_CASE).find(raw)
            ?: Regex("""([+-]?\d+(?:[.,]\d+)?)""").find(raw)
            ?: return null
        return match.groupValues[1].replace(',', '.').toFloatOrNull()?.takeIf { it in -30f..30f }
    }
}

class AudioTechnicalInfoReader(private val context: Context) {

    private val infoCache = LruCache<String, AudioTechnicalInfo>(64)
    private val gainCache = LruCache<String, ReplayGainHelper.ReplayGainTags>(256)

    suspend fun readTechnicalInfo(track: AudioTrack): AudioTechnicalInfo = withContext(Dispatchers.IO) {
        val key = "${track.id}_${track.dateModifiedSec}"
        infoCache.get(key)?.let { return@withContext it }

        var codecLabel: String? = null
        var sampleRateHz: Int? = null
        var channelCount: Int? = null
        var bitDepth: Int? = null
        var bitrateKbps: Int? = track.bitrateKbps.takeIf { it > 0 }
        var detectedMime: String = track.mimeType
        var determinedFromFile = false

        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, track.contentUri, null)
            for (i in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    determinedFromFile = true
                    detectedMime = mime
                    codecLabel = friendlyCodecLabel(mime)
                    if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                        sampleRateHz = format.getInteger(MediaFormat.KEY_SAMPLE_RATE).takeIf { it > 0 }
                    }
                    if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                        channelCount = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).takeIf { it > 0 }
                    }
                    if (format.containsKey(MediaFormat.KEY_BIT_RATE) && bitrateKbps == null) {
                        val bps = format.getInteger(MediaFormat.KEY_BIT_RATE)
                        if (bps > 0) bitrateKbps = bps / 1000
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && format.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                        bitDepth = pcmEncodingToBits(format.getInteger(MediaFormat.KEY_PCM_ENCODING))
                    }
                    break
                }
            }
        } catch (_: Exception) {
            // Fall through to MediaMetadataRetriever safely
        } finally {
            runCatching { extractor.release() }
        }

        if (bitrateKbps == null || sampleRateHz == null) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, track.contentUri)
                if (bitrateKbps == null) {
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                        ?.toIntOrNull()
                        ?.takeIf { it > 0 }
                        ?.let {
                            bitrateKbps = it / 1000
                            determinedFromFile = true
                        }
                }
                if (sampleRateHz == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)
                        ?.toIntOrNull()
                        ?.takeIf { it > 0 }
                        ?.let {
                            sampleRateHz = it
                            determinedFromFile = true
                        }
                }
                if (bitDepth == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITS_PER_SAMPLE)
                        ?.toIntOrNull()
                        ?.takeIf { it > 0 }
                        ?.let {
                            bitDepth = it
                            determinedFromFile = true
                        }
                }
            } catch (_: Exception) {
                // Keep unknowns strictly as null (never invent values)
            } finally {
                runCatching { retriever.release() }
            }
        }

        val gainTags = readReplayGainTags(track.id, track.dateModifiedSec, track.contentUri)
        val formatLabel = inferFormatLabel(track.filePath, detectedMime)

        val info = AudioTechnicalInfo(
            trackId = track.id,
            formatLabel = formatLabel,
            mimeType = detectedMime,
            codecLabel = codecLabel,
            bitrateKbps = bitrateKbps,
            sampleRateHz = sampleRateHz,
            bitDepth = bitDepth,
            channelCount = channelCount,
            durationMs = track.durationMs,
            sizeBytes = track.sizeBytes,
            replayGainTrackDb = gainTags.trackGainDb ?: track.replayGainTrackDb,
            replayGainAlbumDb = gainTags.albumGainDb ?: track.replayGainAlbumDb,
            filePath = track.filePath,
            determinedFromFile = determinedFromFile
        )
        infoCache.put(key, info)
        info
    }

    suspend fun readReplayGainTags(
        trackId: Long,
        dateModifiedSec: Long,
        contentUri: Uri
    ): ReplayGainHelper.ReplayGainTags = withContext(Dispatchers.IO) {
        val key = "${trackId}_${dateModifiedSec}"
        gainCache.get(key)?.let { return@withContext it }

        val parsed = runCatching {
            context.contentResolver.openInputStream(contentUri)?.use { stream ->
                scanReplayGainHeader(stream)
            }
        }.getOrNull() ?: ReplayGainHelper.ReplayGainTags()

        gainCache.put(key, parsed)
        parsed
    }

    private fun scanReplayGainHeader(stream: InputStream): ReplayGainHelper.ReplayGainTags {
        val header = ByteArray(10)
        val readHeader = stream.read(header)
        if (readHeader < 10) return ReplayGainHelper.ReplayGainTags()

        // 1. Check ID3v2 TXXX frames (MP3 / some WAV/AIFF)
        if (header[0] == 'I'.code.toByte() && header[1] == 'D'.code.toByte() && header[2] == '3'.code.toByte()) {
            val majorVersion = header[3].toInt() and 0xFF
            val synchsafe = majorVersion >= 4
            val tagSize = ((header[6].toInt() and 0x7F) shl 21) or
                ((header[7].toInt() and 0x7F) shl 14) or
                ((header[8].toInt() and 0x7F) shl 7) or
                (header[9].toInt() and 0x7F)
            val safeSize = tagSize.coerceAtMost(256 * 1024)
            val data = readFully(stream, safeSize)
            return parseId3ReplayGain(data, synchsafe, (header[5].toInt() and 0x40) != 0)
        }

        // 2. Check FLAC / OGG Vorbis comment block inside first 64 KB
        val tail = readFully(stream, 64 * 1024)
        val combined = ByteArray(readHeader + tail.size)
        System.arraycopy(header, 0, combined, 0, readHeader)
        System.arraycopy(tail, 0, combined, readHeader, tail.size)
        val ascii = String(combined, Charsets.ISO_8859_1)
        val trackMatch = Regex("""REPLAYGAIN_TRACK_GAIN=([+-]?\d+(?:[.,]\d+)?\s*dB?)""", RegexOption.IGNORE_CASE).find(ascii)
        val albumMatch = Regex("""REPLAYGAIN_ALBUM_GAIN=([+-]?\d+(?:[.,]\d+)?\s*dB?)""", RegexOption.IGNORE_CASE).find(ascii)
        return ReplayGainHelper.ReplayGainTags(
            trackGainDb = ReplayGainHelper.parseGainDbString(trackMatch?.groupValues?.getOrNull(1)),
            albumGainDb = ReplayGainHelper.parseGainDbString(albumMatch?.groupValues?.getOrNull(1))
        )
    }

    private fun parseId3ReplayGain(
        data: ByteArray,
        synchsafe: Boolean,
        hasExtendedHeader: Boolean
    ): ReplayGainHelper.ReplayGainTags {
        var pos = 0
        if (hasExtendedHeader && data.size > 4) {
            pos += readInt32(data, 0, synchsafe).coerceAtLeast(4)
        }
        var trackGain: Float? = null
        var albumGain: Float? = null
        while (pos + 10 < data.size) {
            val frameId = String(data, pos, 4, Charsets.ISO_8859_1)
            if (frameId.all { it == '\u0000' }) break
            val frameSize = readInt32(data, pos + 4, synchsafe)
            if (frameSize <= 0 || pos + 10 + frameSize > data.size) break
            if (frameId == "TXXX" && frameSize > 2) {
                val start = pos + 10
                val end = start + frameSize
                val enc = data[start].toInt() and 0xFF
                val charset = when (enc) {
                    1, 2 -> Charsets.UTF_16
                    3 -> Charsets.UTF_8
                    else -> Charsets.ISO_8859_1
                }
                val pair = splitNullTerminated(data, start + 1, end, enc == 1 || enc == 2, charset)
                if (pair != null) {
                    val keyUpper = pair.first.uppercase(Locale.ROOT)
                    if (keyUpper == "REPLAYGAIN_TRACK_GAIN") {
                        trackGain = ReplayGainHelper.parseGainDbString(pair.second)
                    } else if (keyUpper == "REPLAYGAIN_ALBUM_GAIN") {
                        albumGain = ReplayGainHelper.parseGainDbString(pair.second)
                    }
                }
            }
            pos += 10 + frameSize
        }
        return ReplayGainHelper.ReplayGainTags(trackGainDb = trackGain, albumGainDb = albumGain)
    }

    private fun splitNullTerminated(
        data: ByteArray,
        start: Int,
        end: Int,
        twoByteNull: Boolean,
        charset: Charset
    ): Pair<String, String>? {
        var idx = start
        if (twoByteNull) {
            while (idx + 1 < end && !(data[idx] == 0.toByte() && data[idx + 1] == 0.toByte())) idx += 2
            if (idx + 2 >= end) return null
            val key = String(data, start, idx - start, charset).trim('\u0000', ' ')
            val value = String(data, idx + 2, end - (idx + 2), charset).trim('\u0000', ' ')
            return key to value
        } else {
            while (idx < end && data[idx] != 0.toByte()) idx++
            if (idx + 1 >= end) return null
            val key = String(data, start, idx - start, charset).trim('\u0000', ' ')
            val value = String(data, idx + 1, end - (idx + 1), charset).trim('\u0000', ' ')
            return key to value
        }
    }

    private fun readFully(stream: InputStream, maxBytes: Int): ByteArray {
        val buf = ByteArray(maxBytes)
        var offset = 0
        while (offset < maxBytes) {
            val r = stream.read(buf, offset, maxBytes - offset)
            if (r <= 0) break
            offset += r
        }
        return if (offset == buf.size) buf else buf.copyOf(offset)
    }

    private fun readInt32(buf: ByteArray, offset: Int, synchsafe: Boolean): Int {
        return if (synchsafe) {
            ((buf[offset].toInt() and 0x7F) shl 21) or
                ((buf[offset + 1].toInt() and 0x7F) shl 14) or
                ((buf[offset + 2].toInt() and 0x7F) shl 7) or
                (buf[offset + 3].toInt() and 0x7F)
        } else {
            ((buf[offset].toInt() and 0xFF) shl 24) or
                ((buf[offset + 1].toInt() and 0xFF) shl 16) or
                ((buf[offset + 2].toInt() and 0xFF) shl 8) or
                (buf[offset + 3].toInt() and 0xFF)
        }
    }

    private fun pcmEncodingToBits(encoding: Int): Int? = when (encoding) {
        android.media.AudioFormat.ENCODING_PCM_8BIT -> 8
        android.media.AudioFormat.ENCODING_PCM_16BIT -> 16
        android.media.AudioFormat.ENCODING_PCM_24BIT_PACKED -> 24
        android.media.AudioFormat.ENCODING_PCM_32BIT -> 32
        android.media.AudioFormat.ENCODING_PCM_FLOAT -> 32
        else -> null
    }

    private fun friendlyCodecLabel(mime: String): String = when (mime.lowercase(Locale.ROOT)) {
        "audio/mpeg" -> "MP3 (MPEG Layer III)"
        "audio/flac" -> "FLAC (Sin pérdida)"
        "audio/mp4a-latm", "audio/aac" -> "AAC"
        "audio/opus" -> "Opus"
        "audio/vorbis" -> "Vorbis"
        "audio/raw" -> "PCM Sin comprimir"
        "audio/alac" -> "ALAC (Sin pérdida)"
        "audio/3gpp" -> "AMR-NB"
        "audio/amr-wb" -> "AMR-WB"
        else -> mime.substringAfterLast('/').uppercase(Locale.ROOT)
    }

    private fun inferFormatLabel(filePath: String, mimeType: String): String {
        val ext = filePath.substringAfterLast('.', "").uppercase(Locale.ROOT)
        if (ext.length in 2..5 && ext.all { it.isLetterOrDigit() }) return ext
        return when {
            mimeType.contains("flac", true) -> "FLAC"
            mimeType.contains("mpeg", true) -> "MP3"
            mimeType.contains("wav", true) || mimeType.contains("raw", true) -> "WAV"
            mimeType.contains("mp4", true) || mimeType.contains("m4a", true) -> "M4A"
            mimeType.contains("aac", true) -> "AAC"
            mimeType.contains("opus", true) -> "OPUS"
            mimeType.contains("ogg", true) || mimeType.contains("vorbis", true) -> "OGG"
            else -> mimeType.substringAfterLast('/').uppercase(Locale.ROOT).ifBlank { "AUDIO" }
        }
    }
}
