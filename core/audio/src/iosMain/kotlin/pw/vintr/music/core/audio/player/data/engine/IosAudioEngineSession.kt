package pw.vintr.music.core.audio.player.data.engine

import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.FloatVar
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioUnitEQ
import platform.AVFAudio.AVAudioUnitEQFilterTypeParametric
import platform.AVFAudio.installTapOnBus
import platform.AVFAudio.removeTapOnBus
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Shared [AVAudioEngine] used by the equalizer and visualizer.
 *
 * Playback still uses [platform.AVFoundation.AVPlayer]; routing player audio through this graph
 * is not wired yet, so EQ/visualizer taps may be inactive until the graph is integrated.
 */
@OptIn(ExperimentalForeignApi::class)
class IosAudioEngineSession {

    val engine = AVAudioEngine()
    val eqUnit: AVAudioUnitEQ = AVAudioUnitEQ(numberOfBands = DEFAULT_BAND_COUNT.toUInt())

  private var engineRunning = false
    private var tapInstalled = false

    var waveformCallback: ((List<Byte>) -> Unit)? = null

    init {
        configureEqualizerBands()
        engine.attachNode(eqUnit)
        engine.connect(eqUnit, engine.mainMixerNode, null)
    }

    fun ensureReady() {
        if (!engineRunning) {
            try {
                engine.prepare()
                engine.start()
                engineRunning = true
            } catch (_: Throwable) {
                // Engine may fail without a playable input route; EQ band APIs still work.
            }
        }
    }

    fun updateTap(enabled: Boolean) {
        if (enabled) {
            if (tapInstalled) return
            val format = engine.mainMixerNode.outputFormatForBus(0u)
            engine.mainMixerNode.installTapOnBus(
                bus = 0u,
                bufferSize = 4_096u,
                format = format,
            ) { buffer, _ ->
                val callback = waveformCallback ?: return@installTapOnBus
                val frameLength = buffer?.frameLength?.toInt() ?: return@installTapOnBus
                if (frameLength <= 0) return@installTapOnBus
                val channelData = buffer.floatChannelData ?: return@installTapOnBus
                callback(pcmBufferToFftBytes(channelData, frameLength))
            }
            tapInstalled = true
        } else if (tapInstalled) {
            engine.mainMixerNode.removeTapOnBus(0u)
            tapInstalled = false
        }
    }

    fun release() {
        updateTap(enabled = false)
        if (engineRunning) {
            engine.stop()
            engineRunning = false
        }
    }

    private fun configureEqualizerBands() {
        val frequencies = floatArrayOf(32f, 64f, 125f, 250f, 500f, 1_000f, 2_000f, 4_000f, 8_000f, 16_000f)
        for (index in 0 until DEFAULT_BAND_COUNT) {
            val band = eqUnit.bands[index]
            band.filterType = AVAudioUnitEQFilterTypeParametric
            band.frequency = frequencies.getOrElse(index) { 1_000f }
            band.bandwidth = 1f
            band.gain = 0f
            band.bypass = false
        }
    }

    private fun pcmBufferToFftBytes(
        channelData: CPointer<CPointer<FloatVar>>,
        frameLength: Int,
    ): List<Byte> {
        val samples = channelData[0] ?: return emptyList()
        val bucketCount = 128
        val bucketSize = (frameLength / bucketCount).coerceAtLeast(1)
        val result = ArrayList<Byte>(bucketCount * 2)
        var offset = 0
        repeat(bucketCount) {
            var sumSquares = 0f
            var count = 0
            val end = (offset + bucketSize).coerceAtMost(frameLength)
            for (i in offset until end) {
                val value = samples[i]
                sumSquares += value * value
                count++
            }
            val rms = if (count == 0) 0f else sqrt(sumSquares / count)
            val scaled = (rms * 512f).coerceIn(0f, 127f).toInt()
            result += scaled.toByte()
            result += (128 - scaled).toByte()
            offset += bucketSize
        }
        return result
    }

    companion object {
        const val DEFAULT_BAND_COUNT = 10
        const val MIN_LEVEL_MILLIBELS = -1_500
        const val MAX_LEVEL_MILLIBELS = 1_500
    }
}