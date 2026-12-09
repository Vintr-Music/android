package pw.vintr.music.core.audio.visualizer.domain.interactor

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.shareIn
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.audio.visualizer.domain.controller.VisualizerController
import pw.vintr.music.core.audio.visualizer.domain.model.VisualizerState
import pw.vintr.music.core.domain.base.BaseInteractor

class VisualizerInteractor(
    private val visualizerController: VisualizerController,
    playerInteractor: PlayerInteractor,
) : BaseInteractor() {

    val visualizerStateFlow = combine(
        visualizerController.waveformData,
        playerInteractor.playerState,
    ) { data, playerState ->
        val showVisualizer = playerState.currentTrack != null

        if (playerState.status == PlayerStatusModel.PLAYING && showVisualizer) {
            VisualizerState(
                bytes = data,
                enabled = true,
            )
        } else {
            VisualizerState(
                bytes = listOf(),
                enabled = showVisualizer,
            )
        }
    }.shareIn(scope = this, started = SharingStarted.Lazily, replay = 1)

    fun setPermissionGranted(permissionGranted: Boolean) {
        visualizerController.setPermissionGranted(permissionGranted)
    }
}