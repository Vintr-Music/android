package pw.vintr.music.core.audio.visualizer.data.controller

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.player.data.engine.IosAudioEngineSession
import pw.vintr.music.core.audio.visualizer.domain.controller.VisualizerController

class IosVisualizerController(
    private val audioEngineSession: IosAudioEngineSession,
) : VisualizerController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val permissionGranted = MutableStateFlow(false)
    private val waveformDataState = MutableStateFlow<List<Byte>>(emptyList())

    override val waveformData = waveformDataState.asStateFlow()

    init {
        audioEngineSession.waveformCallback = { bytes ->
            waveformDataState.value = bytes
        }
        scope.launch {
            permissionGranted.collectLatest { granted ->
                if (granted) {
                    audioEngineSession.ensureReady()
                    audioEngineSession.updateTap(enabled = true)
                } else {
                    audioEngineSession.updateTap(enabled = false)
                    waveformDataState.value = emptyList()
                }
            }
        }
    }

    override fun setPermissionGranted(permissionGranted: Boolean) {
        this.permissionGranted.value = permissionGranted
    }
}