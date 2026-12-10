package pw.vintr.music.artistdetails.presentation.model

import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.model.track.TrackModel

internal data class ArtistTracksScreenData(
    val artist: ArtistModel,
    val tracks: List<TrackModel>,
    val totalCount: Int,
    val playingState: PlayingState,
    val hasNextPage: Boolean,
    val hasFailedPage: Boolean,
    val loadingNextPage: Boolean,
) {
    val title = artist.name

    data class PlayingState(
        val playingTrack: TrackModel? = null,
        val playerStatus: PlayerStatusModel = PlayerStatusModel.IDLE,
    )
}
