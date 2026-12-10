package pw.vintr.music.artistdetails.presentation.model

import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.domain.pagination.model.PageModel

internal data class ArtistDetailsScreenData(
    val artist: ArtistModel,
    val albums: List<AlbumModel>,
    val isFavorite: Boolean,
    val tracksPage: PageModel<TrackModel>,
    val sessionId: String,
) {
    val title = artist.name
}

internal data class ArtistPlayingState(
    val playingTrack: TrackModel? = null,
    val playerStatus: PlayerStatusModel = PlayerStatusModel.IDLE,
)
