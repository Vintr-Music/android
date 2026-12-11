package pw.vintr.music.core.audio.visualizer.data.controller

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.core.audio.visualizer.domain.controller.VisualizerController
import java.util.concurrent.atomic.AtomicBoolean
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Desktop visualizer stub.
 *
 * LibVLC `audio().callback(...)` **replaces** normal speaker output — PCM goes
 * only to the callback. Registering it for waveform analysis caused silent
 * playback while the transport still advanced. A proper desktop visualizer needs
 * either JavaSound pass-through in the callback or another non-invasive source.
 */
class VlcjVisualizerController : VisualizerController {

    private val logger = Logger.getLogger(VlcjVisualizerController::class.java.name)
    private val permissionGranted = AtomicBoolean(false)
    private val waveformDataState = MutableStateFlow<List<Byte>>(emptyList())

    override val waveformData = waveformDataState.asStateFlow()

    override fun setPermissionGranted(permissionGranted: Boolean) {
        this.permissionGranted.set(permissionGranted)
        waveformDataState.value = emptyList()
        if (permissionGranted) {
            logger.log(
                Level.INFO,
                "Desktop visualizer callback is disabled so LibVLC can use speaker output",
            )
        }
    }
}
