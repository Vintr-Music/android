package pw.vintr.music.library.presentation.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.artistdetails.presentation.navigation.ArtistDetailsNavigationScreen
import pw.vintr.music.artistlist.presentation.navigation.ArtistListNavigationScreen
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.useCase.GetArtistListUseCase
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.favorite.albumfavoritelist.presentation.navigation.AlbumFavoriteListNavigationScreen
import pw.vintr.music.favorite.artistfavoritelist.presentation.navigation.ArtistFavoriteListNavigationScreen
import pw.vintr.music.library.presentation.model.LibraryScreenData
import pw.vintr.music.playlist.list.presentation.navigation.PlaylistListNavigationScreen

internal class LibraryViewModel(
    private val getArtistListUseCase: GetArtistListUseCase,
) : BaseViewModel() {

    companion object {
        private const val MAX_ARTISTS_DISPLAY = 9
    }

    private val _screenState = MutableStateFlow<BaseScreenState<LibraryScreenData>>(
        value = BaseScreenState.Loading()
    )

    val screenState = _screenState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        _screenState.loadWithStateHandling { loadScreenData() }
    }

    fun refreshData() {
        _screenState.refreshWithStateHandling { loadScreenData() }
    }

    private suspend fun loadScreenData() = LibraryScreenData(
        artists = getArtistListUseCase
            .invoke()
            .shuffled()
            .take(MAX_ARTISTS_DISPLAY)
    )

    fun openFavoriteArtists() {
        navigator.forward(ArtistFavoriteListNavigationScreen)
    }

    fun openFavoriteAlbums() {
        navigator.forward(AlbumFavoriteListNavigationScreen)
    }

    fun openPlaylists() {
        navigator.forward(PlaylistListNavigationScreen)
    }

    fun openAllArtists() {
        navigator.forward(ArtistListNavigationScreen)
    }

    fun openArtist(artist: ArtistModel) {
        navigator.forward(ArtistDetailsNavigationScreen(artist))
    }
}
