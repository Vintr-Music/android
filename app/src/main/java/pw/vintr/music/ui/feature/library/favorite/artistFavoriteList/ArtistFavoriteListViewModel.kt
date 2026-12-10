package pw.vintr.music.ui.feature.library.favorite.artistFavoriteList
import pw.vintr.music.artistdetails.presentation.navigation.ArtistDetailsNavigationScreen

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import pw.vintr.music.domain.favorite.FavoriteArtistsInteractor
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.presentation.base.mapToScreenState
import pw.vintr.music.ui.navigation.Screen

class ArtistFavoriteListViewModel(
    private val favoriteArtistsInteractor: FavoriteArtistsInteractor
) : BaseViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val screenState = favoriteArtistsInteractor.dataFlow
        .mapLatest(::mapToScreenState)
        .stateInThis(BaseScreenState.Loading())

    init {
        loadData()
    }

    fun loadData() {
        launch { favoriteArtistsInteractor.loadData() }
    }

    fun refreshData() {
        launch { favoriteArtistsInteractor.refreshData() }
    }

    fun onArtistClick(artist: ArtistModel) {
        navigator.forward(ArtistDetailsNavigationScreen(artist))
    }
}