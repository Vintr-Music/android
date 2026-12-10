package pw.vintr.music.ui.feature.library.artist
import pw.vintr.music.artistdetails.presentation.navigation.ArtistDetailsNavigationScreen

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.useCase.GetArtistListUseCase
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.ui.navigation.Screen

class ArtistListViewModel(
    private val getArtistListUseCase: GetArtistListUseCase
) : BaseViewModel() {

    private val _screenState = MutableStateFlow<BaseScreenState<List<ArtistModel>>>(
        value = BaseScreenState.Loading()
    )

    val screenState = _screenState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        _screenState.loadWithStateHandling { getArtistListUseCase.invoke() }
    }

    fun refreshData() {
        _screenState.refreshWithStateHandling { getArtistListUseCase.invoke() }
    }

    fun onArtistClick(artist: ArtistModel) {
        navigator.forward(ArtistDetailsNavigationScreen(artist))
    }
}