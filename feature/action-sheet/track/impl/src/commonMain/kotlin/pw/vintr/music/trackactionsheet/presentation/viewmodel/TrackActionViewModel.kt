package pw.vintr.music.trackactionsheet.presentation.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import pw.vintr.music.albumdetails.presentation.navigation.AlbumDetailsNavigationScreen
import pw.vintr.music.artistdetails.presentation.navigation.ArtistDetailsNavigationScreen
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.playlist.addtrack.presentation.navigation.PlaylistAddTrackNavigationScreen
import pw.vintr.music.trackactionsheet.domain.model.TrackAction
import pw.vintr.music.trackactionsheet.presentation.entity.TrackActionResult

internal class TrackActionViewModel(
    private val playerInteractor: PlayerInteractor,
) : BaseViewModel() {

    fun openAlbum(trackModel: TrackModel) {
        navigator.closeNowPlaying()
        navigator.forward(AlbumDetailsNavigationScreen(trackModel.metadata.albumModel))
        navigator.back(NavigatorType.Root)
    }

    fun openArtist(trackModel: TrackModel) {
        navigator.closeNowPlaying()
        navigator.forward(ArtistDetailsNavigationScreen(trackModel.metadata.artists.first()))
        navigator.back(NavigatorType.Root)
    }

    fun playNext(trackModel: TrackModel) {
        launch(Dispatchers.Main) {
            playerInteractor.setPlayNext(listOf(trackModel))
            navigator.back(NavigatorType.Root)
        }
    }

    fun addToQueue(trackModel: TrackModel) {
        launch(Dispatchers.Main) {
            playerInteractor.addToQueue(listOf(trackModel))
            navigator.back(NavigatorType.Root)
        }
    }

    fun addToPlaylist(trackModel: TrackModel) {
        navigator.back(NavigatorType.Root)
        navigator.forward(
            screen = PlaylistAddTrackNavigationScreen(trackModel.md5),
            type = NavigatorType.Root,
        )
    }

    fun deleteFromPlaylist() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = TrackActionResult.KEY,
            result = TrackActionResult(TrackAction.DELETE_FROM_PLAYLIST),
        )
    }
}
