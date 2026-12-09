package pw.vintr.music.core.audio.visualizer.data.controller

import android.media.audiofx.Visualizer
import android.media.audiofx.Visualizer.OnDataCaptureListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.player.data.session.AudioSessionRepository
import pw.vintr.music.core.audio.visualizer.domain.controller.VisualizerController

class AndroidVisualizerController(
    private val audioSessionRepository: AudioSessionRepository,
) : VisualizerController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var visualizer: Visualizer? = null
    private val permissionGranted = MutableStateFlow(false)
    private val waveformDataState = MutableStateFlow<List<Byte>>(emptyList())

    override val waveformData = waveformDataState.asStateFlow()

    init {
        scope.launch {
            combine(
                audioSessionRepository.getSessionIdFlow(),
                permissionGranted,
            ) { sessionId, granted -> sessionId to granted }
                .collectLatest { (sessionId, granted) ->
                    attachVisualizer(sessionId, granted)
                }
        }
    }

    private fun attachVisualizer(sessionId: Int, granted: Boolean) {
        visualizer?.release()
        visualizer = null
        waveformDataState.value = emptyList()

        if (sessionId == -1 || !granted) return

        visualizer = Visualizer(sessionId).apply {
            setCaptureSize(Visualizer.getCaptureSizeRange()[1])
            setDataCaptureListener(
                object : OnDataCaptureListener {
                    override fun onWaveFormDataCapture(p0: Visualizer?, p1: ByteArray?, p2: Int) {
                        waveformDataState.value = (p1 ?: byteArrayOf()).toList()
                    }

                    override fun onFftDataCapture(p0: Visualizer?, p1: ByteArray?, p2: Int) {
                        waveformDataState.value = (p1 ?: byteArrayOf()).toList()
                    }
                },
                Visualizer.getMaxCaptureRate() / 2,
                false,
                true,
            )
            setEnabled(true)
        }
    }

    override fun setPermissionGranted(permissionGranted: Boolean) {
        this.permissionGranted.value = permissionGranted
    }
}