package pw.vintr.music.core.audio.visualizer.data.controller

import com.sun.jna.Pointer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.core.audio.player.data.engine.VlcjPlaybackCore
import pw.vintr.music.core.audio.visualizer.domain.controller.VisualizerController
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.callback.AudioCallbackAdapter
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

class VlcjVisualizerController(
    private val playbackCore: VlcjPlaybackCore,
) : VisualizerController {

    private val permissionGranted = AtomicBoolean(false)
    private val callbackRegistered = AtomicBoolean(false)
    private val waveformDataState = MutableStateFlow<List<Byte>>(emptyList())

    override val waveformData = waveformDataState.asStateFlow()

    private val audioCallback = object : AudioCallbackAdapter() {
        override fun play(mediaPlayer: MediaPlayer, samples: Pointer, sampleCount: Int, pts: Long) {
            if (!permissionGranted.get()) return
            val byteCount = (sampleCount * 2 * 2).coerceAtLeast(0)
            if (byteCount == 0) return
            val buffer = samples.getByteArray(0, byteCount)
            waveformDataState.value = pcmToVisualizerBytes(buffer, sampleCount)
        }

        override fun flush(mediaPlayer: MediaPlayer, pts: Long) {
            waveformDataState.value = emptyList()
        }
    }

    override fun setPermissionGranted(permissionGranted: Boolean) {
        this.permissionGranted.set(permissionGranted)
        if (!permissionGranted) {
            waveformDataState.value = emptyList()
            return
        }
        if (!playbackCore.initialize()) return
        playbackCore.withPlayer { player ->
            if (callbackRegistered.compareAndSet(false, true)) {
                player.audio().callback("S16N", 44_100, 2, audioCallback)
            }
        }
    }

    private fun pcmToVisualizerBytes(buffer: ByteArray, sampleFrames: Int): List<Byte> {
        val bucketCount = 128
        val sampleCount = sampleFrames.coerceAtLeast(1)
        val bucketSize = (sampleCount / bucketCount).coerceAtLeast(1)
        val result = ArrayList<Byte>(bucketCount * 2)
        var offset = 0
        repeat(bucketCount) {
            var sumSquares = 0.0
            var count = 0
            val end = (offset + bucketSize).coerceAtMost(sampleCount)
            for (index in offset until end) {
                val low = buffer.getOrNull(index * 2)?.toInt() ?: continue
                val high = buffer.getOrNull(index * 2 + 1)?.toInt() ?: continue
                val value = (high shl 8) or (low and 0xFF)
                val sample = if (value and 0x8000 != 0) value or -0x10000 else value
                sumSquares += (sample * sample).toDouble()
                count++
            }
            val rms = if (count == 0) 0.0 else sqrt(sumSquares / count)
            val scaled = (rms / Short.MAX_VALUE * 127.0).coerceIn(0.0, 127.0).toInt()
            result += scaled.toByte()
            result += (128 - scaled).toByte()
            offset += bucketSize
        }
        return result
    }
}