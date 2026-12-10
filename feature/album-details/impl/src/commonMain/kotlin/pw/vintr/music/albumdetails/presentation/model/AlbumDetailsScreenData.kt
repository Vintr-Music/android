package pw.vintr.music.albumdetails.presentation.model

import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.model.track.TrackModel

internal data class AlbumDetailsScreenData(
    val album: AlbumModel,
    val tracks: List<TrackModel>,
    val isFavorite: Boolean,
) {
    val title = album.name
    val subtitle = album.artistAndYear
}

internal data class AlbumPlayingState(
    val playingTrack: TrackModel? = null,
    val playerStatus: PlayerStatusModel = PlayerStatusModel.IDLE,
)
