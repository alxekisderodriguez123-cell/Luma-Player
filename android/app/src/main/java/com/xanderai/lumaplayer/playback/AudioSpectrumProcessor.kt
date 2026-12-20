package com.xanderai.lumaplayer.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Collections
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class AudioVisualizerFrame(
    val spectrumBands: FloatArray = FloatArray(32) { 0f },
    val waveformSamples: FloatArray = FloatArray(64) { 0f },
    val energy: Float = 0f,
    val bassEnergy: Float = 0f,
    val midEnergy: Float = 0f,
    val trebleEnergy: Float = 0f,
    val leftLevel: Float = 0f,
    val rightLevel: Float = 0f,
    val leftPeak: Float = 0f,
    val rightPeak: Float = 0f,
    val hasStereoChannels: Boolean = false,
    val hasSignal: Boolean = false,
    val timestampNs: Long = 0L
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AudioVisualizerFrame) return false
        return energy == other.energy &&
            bassEnergy == other.bassEnergy &&
            midEnergy == other.midEnergy &&
            trebleEnergy == other.trebleEnergy &&
            leftLevel == other.leftLevel &&
            rightLevel == other.rightLevel &&
            leftPeak == other.leftPeak &&
            rightPeak == other.rightPeak &&
            hasStereoChannels == other.hasStereoChannels &&
            hasSignal == other.hasSignal &&
            timestampNs == other.timestampNs &&
            spectrumBands.contentEquals(other.spectrumBands) &&
            waveformSamples.contentEquals(other.waveformSamples)
    }

    override fun hashCode(): Int {
        var result = spectrumBands.contentHashCode()
        result = 31 * result + waveformSamples.contentHashCode()
        result = 31 * result + energy.hashCode()
        result = 31 * result + bassEnergy.hashCode()
        result = 31 * result + midEnergy.hashCode()
        result = 31 * result + trebleEnergy.hashCode()
        result = 31 * result + leftLevel.hashCode()
        result = 31 * result + rightLevel.hashCode()
        result = 31 * result + leftPeak.hashCode()
        result = 31 * result + rightPeak.hashCode()
        result = 31 * result + hasStereoChannels.hashCode()
        result = 31 * result + hasSignal.hashCode()
        result = 31 * result + timestampNs.hashCode()
        return result
    }
}

/**
 * Real-time PCM audio analyzer plugged directly into Media3's TeeAudioProcessor.
 * - Uses zero RECORD_AUDIO permission and zero duplicate audio capture.
 * - Slices the duplicated ByteBuffer so non-zero buffer.position() never returns stale/zero bytes.
 * - Supports PCM-16, PCM-24, PCM-32, and PCM-Float.
 * - Computes true independent Left/Right stereo RMS & peak levels (or mirrors coherently on mono).
 * - Uses named consumer tokens so Player, Equalizer, and Widget never clobber each other.
 */
@OptIn(UnstableApi::class)
class AudioSpectrumSink : TeeAudioProcessor.AudioBufferSink {

    private val _visualizerFrame = MutableStateFlow(AudioVisualizerFrame())
    val visualizerFrame: StateFlow<AudioVisualizerFrame> = _visualizerFrame.asStateFlow()

    private val activeConsumers = Collections.synchronizedSet(mutableSetOf<String>())

    private var sampleRateHz = 44100
    private var channelCount = 2
    private var encoding = C.ENCODING_PCM_16BIT

    private val fftSize = 512
    private val real = FloatArray(fftSize)
    private val imag = FloatArray(fftSize)
    private val hannWindow = FloatArray(fftSize) { i ->
        (0.5 * (1.0 - cos(2.0 * PI * i / (fftSize - 1)))).toFloat()
    }
    private val smoothedBands = FloatArray(32) { 0f }
    private var smoothedLeft = 0f
    private var smoothedRight = 0f
    private var peakLeft = 0f
    private var peakRight = 0f
    private var lastEmitNs = 0L

    /** Output gain factor (0..1) mirrored from ExoPlayer volume so meters reflect real volume changes. */
    @Volatile
    var outputGainFactor: Float = 1f

    /** Legacy toggle preserved for backwards compatibility; prefer acquireConsumer/releaseConsumer. */
    @Volatile
    var visualizerActive: Boolean = false

    fun setConsumerActive(key: String, active: Boolean) {
        if (active) activeConsumers.add(key) else activeConsumers.remove(key)
    }

    private fun isAnyConsumerActive(): Boolean {
        return visualizerActive || activeConsumers.isNotEmpty()
    }

    override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        this.sampleRateHz = sampleRateHz
        this.channelCount = channelCount.coerceAtLeast(1)
        this.encoding = encoding
        smoothedBands.fill(0f)
        smoothedLeft = 0f
        smoothedRight = 0f
        peakLeft = 0f
        peakRight = 0f
        _visualizerFrame.value = AudioVisualizerFrame()
    }

    override fun handleBuffer(buffer: ByteBuffer) {
        if (!isAnyConsumerActive()) return
        val now = System.nanoTime()
        if (now - lastEmitNs < 24_000_000L) return // ~40 FPS UI cap for silky VU ballistics
        lastEmitNs = now

        // IMPORTANT: slice() rebases index 0 at buffer.position() so Media3 pooled DirectByteBuffers
        // never read stale or zero bytes preceding the active frame window.
        val slice = buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN).slice()
        val remaining = slice.remaining()
        val bytesPerSample = when (encoding) {
            C.ENCODING_PCM_16BIT -> 2
            C.ENCODING_PCM_24BIT -> 3
            C.ENCODING_PCM_32BIT, C.ENCODING_PCM_FLOAT -> 4
            else -> return
        }
        val frameStride = channelCount * bytesPerSample
        val totalFrames = remaining / frameStride
        if (totalFrames < 16) return

        val waveOut = FloatArray(64)
        real.fill(0f)
        imag.fill(0f)

        val step = (totalFrames / fftSize).coerceAtLeast(1)
        val gain = outputGainFactor.coerceIn(0f, 1f)
        val isStereo = channelCount >= 2

        var sampleIndex = 0
        var sumSqMono = 0f
        var sumSqLeft = 0f
        var sumSqRight = 0f
        var frameOffset = 0

        while (frameOffset < totalFrames && sampleIndex < fftSize) {
            val baseByte = frameOffset * frameStride
            var chSum = 0f
            var sLeft = 0f
            var sRight = 0f

            for (ch in 0 until channelCount) {
                val sample = readNormalizedSample(slice, baseByte + ch * bytesPerSample, encoding) * gain
                chSum += sample
                if (ch == 0) sLeft = sample
                if (ch == 1) sRight = sample
            }
            val mono = chSum / channelCount
            if (!isStereo) sRight = mono

            real[sampleIndex] = mono * hannWindow[sampleIndex]
            sumSqMono += mono * mono
            sumSqLeft += sLeft * sLeft
            sumSqRight += sRight * sRight

            if (sampleIndex < 64) {
                waveOut[sampleIndex] = (mono * 1.45f).coerceIn(-1f, 1f)
            }
            sampleIndex++
            frameOffset += step
        }

        if (sampleIndex < 16) return
        fft(real, imag)

        val bandCount = 32
        val halfBins = fftSize / 2
        val bands = FloatArray(bandCount)
        var bassSum = 0f
        var midSum = 0f
        var trebleSum = 0f
        for (b in 0 until bandCount) {
            // Logarithmic bin grouping for natural musical spectrum
            val lowRatio = b.toFloat() / bandCount
            val highRatio = (b + 1).toFloat() / bandCount
            val startBin = (1 + (lowRatio * lowRatio * (halfBins - 2)).toInt()).coerceIn(1, halfBins - 1)
            val endBin = (startBin + 1 + ((highRatio * highRatio - lowRatio * lowRatio) * halfBins).toInt())
                .coerceIn(startBin + 1, halfBins)

            var magSum = 0f
            for (k in startBin until endBin) {
                val mag = sqrt(real[k] * real[k] + imag[k] * imag[k])
                magSum += mag
            }
            val avgMag = magSum / (endBin - startBin)
            // Calibrated logarithmic response so real music spans the dynamic range vividly
            val dbNorm = (ln(1f + avgMag * 3.8f) / 3.2f).coerceIn(0f, 1f)
            val tilt = 1f + b * 0.022f
            val target = min(1f, dbNorm * tilt)
            val prev = smoothedBands[b]
            val smoothed = if (target > prev) {
                prev * 0.24f + target * 0.76f
            } else {
                prev * 0.78f + target * 0.22f
            }
            smoothedBands[b] = smoothed
            bands[b] = smoothed

            when {
                b < 7 -> bassSum += smoothed
                b < 20 -> midSum += smoothed
                else -> trebleSum += smoothed
            }
        }

        val rmsMono = sqrt(sumSqMono / sampleIndex).coerceIn(0f, 1f)
        val rmsLeft = sqrt(sumSqLeft / sampleIndex).coerceIn(0f, 1f)
        val rmsRight = sqrt(sumSqRight / sampleIndex).coerceIn(0f, 1f)

        // Perceptual VU curve so typical -18 dBFS..-3 dBFS tracks animate crisply without clipping
        val rawLeft = mapRmsToVu(rmsLeft)
        val rawRight = mapRmsToVu(rmsRight)
        val rawMono = mapRmsToVu(rmsMono)

        // Smooth ballistic attack/decay
        smoothedLeft = if (rawLeft > smoothedLeft) {
            smoothedLeft * 0.22f + rawLeft * 0.78f
        } else {
            smoothedLeft * 0.80f + rawLeft * 0.20f
        }
        smoothedRight = if (rawRight > smoothedRight) {
            smoothedRight * 0.22f + rawRight * 0.78f
        } else {
            smoothedRight * 0.80f + rawRight * 0.20f
        }

        // Peak-hold dots with gentle gravity falloff
        peakLeft = if (smoothedLeft >= peakLeft) smoothedLeft else (peakLeft - 0.022f).coerceAtLeast(smoothedLeft)
        peakRight = if (smoothedRight >= peakRight) smoothedRight else (peakRight - 0.022f).coerceAtLeast(smoothedRight)

        val bassAvg = (bassSum / 7f).coerceIn(0f, 1f)
        val midAvg = (midSum / 13f).coerceIn(0f, 1f)
        val trebleAvg = (trebleSum / 12f).coerceIn(0f, 1f)

        // Blend subtle spectral presence so quiet high-energy passages remain expressive
        val activeSignal = (rawMono > 0.008f || bassAvg > 0.01f || rmsMono > 0.001f)

        _visualizerFrame.value = AudioVisualizerFrame(
            spectrumBands = bands,
            waveformSamples = waveOut,
            energy = rawMono,
            bassEnergy = bassAvg,
            midEnergy = midAvg,
            trebleEnergy = trebleAvg,
            leftLevel = smoothedLeft.coerceIn(0f, 1f),
            rightLevel = (if (isStereo) smoothedRight else smoothedLeft).coerceIn(0f, 1f),
            leftPeak = peakLeft.coerceIn(0f, 1f),
            rightPeak = (if (isStereo) peakRight else peakLeft).coerceIn(0f, 1f),
            hasStereoChannels = isStereo,
            hasSignal = activeSignal,
            timestampNs = now
        )
    }

    private fun mapRmsToVu(rms: Float): Float {
        if (rms <= 0.0008f) return 0f
        // Log-compressed VU mapping: rms=0.05 -> ~0.37, rms=0.18 -> ~0.68, rms=0.45 -> ~0.95
        return (ln(1f + rms * 18f) / ln(1f + 18f * 0.52f)).coerceIn(0f, 1f)
    }

    private fun readNormalizedSample(buf: ByteBuffer, byteOffset: Int, enc: Int): Float {
        return when (enc) {
            C.ENCODING_PCM_16BIT -> buf.getShort(byteOffset).toFloat() / 32768f
            C.ENCODING_PCM_24BIT -> {
                val b0 = buf.get(byteOffset).toInt() and 0xFF
                val b1 = buf.get(byteOffset + 1).toInt() and 0xFF
                val b2 = buf.get(byteOffset + 2).toInt() // sign-extended high byte
                val sample24 = (b2 shl 16) or (b1 shl 8) or b0
                sample24.toFloat() / 8388608f
            }
            C.ENCODING_PCM_32BIT -> buf.getInt(byteOffset).toFloat() / 2147483648f
            C.ENCODING_PCM_FLOAT -> buf.getFloat(byteOffset).coerceIn(-1f, 1f)
            else -> 0f
        }
    }

    fun decayTowardZero() {
        var anyNonZero = false
        for (i in smoothedBands.indices) {
            val v = smoothedBands[i] * 0.72f
            smoothedBands[i] = if (v < 0.005f) 0f else v
            if (smoothedBands[i] > 0f) anyNonZero = true
        }
        smoothedLeft = (smoothedLeft * 0.70f).let { if (it < 0.005f) 0f else it }
        smoothedRight = (smoothedRight * 0.70f).let { if (it < 0.005f) 0f else it }
        peakLeft = (peakLeft - 0.045f).coerceAtLeast(smoothedLeft)
        peakRight = (peakRight - 0.045f).coerceAtLeast(smoothedRight)
        if (!anyNonZero && smoothedLeft == 0f && smoothedRight == 0f) {
            _visualizerFrame.value = AudioVisualizerFrame()
            return
        }
        val prev = _visualizerFrame.value
        val decayedWave = FloatArray(prev.waveformSamples.size) { i ->
            val v = prev.waveformSamples[i] * 0.65f
            if (abs(v) < 0.004f) 0f else v
        }
        _visualizerFrame.value = AudioVisualizerFrame(
            spectrumBands = smoothedBands.copyOf(),
            waveformSamples = decayedWave,
            energy = max(0f, prev.energy * 0.70f),
            bassEnergy = max(0f, prev.bassEnergy * 0.70f),
            midEnergy = max(0f, prev.midEnergy * 0.70f),
            trebleEnergy = max(0f, prev.trebleEnergy * 0.70f),
            leftLevel = smoothedLeft,
            rightLevel = smoothedRight,
            leftPeak = peakLeft,
            rightPeak = peakRight,
            hasStereoChannels = prev.hasStereoChannels,
            hasSignal = anyNonZero || smoothedLeft > 0f || smoothedRight > 0f,
            timestampNs = System.nanoTime()
        )
    }

    fun reset() {
        smoothedBands.fill(0f)
        smoothedLeft = 0f
        smoothedRight = 0f
        peakLeft = 0f
        peakRight = 0f
        _visualizerFrame.value = AudioVisualizerFrame()
    }

    private fun fft(re: FloatArray, im: FloatArray) {
        val n = re.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = re[i]; re[i] = re[j]; re[j] = tr
                val ti = im[i]; im[i] = im[j]; im[j] = ti
            }
        }
        var len = 2
        while (len <= n) {
            val ang = (-2.0 * PI / len)
            val wlenRe = cos(ang).toFloat()
            val wlenIm = sin(ang).toFloat()
            var i = 0
            while (i < n) {
                var wRe = 1f
                var wIm = 0f
                for (k in 0 until len / 2) {
                    val uRe = re[i + k]
                    val uIm = im[i + k]
                    val idx = i + k + len / 2
                    val vRe = re[idx] * wRe - im[idx] * wIm
                    val vIm = re[idx] * wIm + im[idx] * wRe
                    re[i + k] = uRe + vRe
                    im[i + k] = uIm + vIm
                    re[idx] = uRe - vRe
                    im[idx] = uIm - vIm
                    val nextWRe = wRe * wlenRe - wIm * wlenIm
                    wIm = wRe * wlenIm + wIm * wlenRe
                    wRe = nextWRe
                }
                i += len
            }
            len = len shl 1
        }
    }
}
