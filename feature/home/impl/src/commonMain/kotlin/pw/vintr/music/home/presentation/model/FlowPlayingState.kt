package pw.vintr.music.home.presentation.model

import androidx.compose.runtime.Stable
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.domain.library.model.track.TrackModel

@Stable
internal data class FlowPlayingState(
    val playingTrack: TrackModel? = null,
    val playerStatus: PlayerStatusModel = PlayerStatusModel.IDLE,
    val currentIsFlow: Boolean = false,
)
