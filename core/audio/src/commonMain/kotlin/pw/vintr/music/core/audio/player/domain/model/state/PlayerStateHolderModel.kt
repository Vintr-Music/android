package pw.vintr.music.core.audio.player.domain.model.state

import pw.vintr.music.core.audio.player.domain.model.config.PlayerRepeatMode
import pw.vintr.music.core.audio.player.domain.model.config.PlayerShuffleMode
import pw.vintr.music.core.audio.player.domain.model.session.PlayerSessionModel
import pw.vintr.music.core.domain.library.model.track.TrackModel

data class PlayerStateHolderModel(
    val session: PlayerSessionModel = PlayerSessionModel.Empty,
    val currentTrack: TrackModel? = null,
    val status: PlayerStatusModel = PlayerStatusModel.IDLE,
    val repeatMode: PlayerRepeatMode = PlayerRepeatMode.OFF,
    val shuffleMode: PlayerShuffleMode = PlayerShuffleMode.OFF,
) {
    val currentTrackIndex = session.tracks.indexOf(currentTrack)
}