package pw.vintr.music.favorite.albumfavoritelist.presentation.viewmodel

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import pw.vintr.music.albumdetails.presentation.navigation.AlbumDetailsNavigationScreen
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.presentation.base.mapToScreenState
import pw.vintr.music.favorite.domain.FavoriteAlbumsInteractor

internal class AlbumFavoriteListViewModel(
    private val favoriteAlbumsInteractor: FavoriteAlbumsInteractor,
) : BaseViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val screenState = favoriteAlbumsInteractor.dataFlow
        .mapLatest(::mapToScreenState)
        .stateInThis(BaseScreenState.Loading())

    init {
        loadData()
    }

    fun loadData() {
        launch { favoriteAlbumsInteractor.loadData() }
    }

    fun refreshData() {
        launch { favoriteAlbumsInteractor.refreshData() }
    }

    fun onAlbumClick(album: AlbumModel) {
        navigator.forward(AlbumDetailsNavigationScreen(album))
    }
}
