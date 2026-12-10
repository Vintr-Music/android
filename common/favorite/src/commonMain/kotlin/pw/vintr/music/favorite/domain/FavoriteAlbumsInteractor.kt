package pw.vintr.music.favorite.domain

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.shareIn
import pw.vintr.music.core.data.library.mapper.toDto
import pw.vintr.music.core.data.library.mapper.toModel
import pw.vintr.music.core.domain.base.BaseDomainState
import pw.vintr.music.core.domain.base.BaseInteractor
import pw.vintr.music.core.domain.base.updateLoaded
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.network.NetworkConfig
import pw.vintr.music.favorite.data.dto.FavoriteAlbumDto
import pw.vintr.music.favorite.data.repository.FavoriteRepository

class FavoriteAlbumsInteractor(
    private val favoriteRepository: FavoriteRepository,
) : BaseInteractor() {

    sealed class Event {

        abstract val album: AlbumModel

        data class Added(override val album: AlbumModel) : Event()

        data class Removed(override val album: AlbumModel) : Event()
    }

    private val _dataFlow: MutableStateFlow<BaseDomainState<List<AlbumModel>>> = MutableStateFlow(
        value = BaseDomainState.Loading()
    )
    val dataFlow = _dataFlow.shareIn(
        scope = this,
        started = SharingStarted.Lazily,
        replay = 1
    )

    private val _events = Channel<Event>()
    val events by lazy {
        _events
            .receiveAsFlow()
            .shareIn(scope = this, started = SharingStarted.Lazily)
    }

    suspend fun loadData() {
        _dataFlow.loadWithStateHandling { getFavoriteAlbums() }
    }

    suspend fun refreshData() {
        _dataFlow.refreshWithStateHandling { getFavoriteAlbums() }
    }

    private suspend fun getFavoriteAlbums() = favoriteRepository
        .getFavoriteAlbums()
        .map { it.toModel(NetworkConfig.BASE_URL) }

    suspend fun isInFavorites(albumModel: AlbumModel): Boolean {
        return runCatching {
            favoriteRepository.getAlbumIsFavorite(albumModel.toDto())
        }.getOrElse {
            it.printStackTrace()

            _dataFlow.value.let { freezeData ->
                freezeData is BaseDomainState.Loaded &&
                    freezeData.data.contains(albumModel)
            }
        }
    }

    suspend fun addToFavorites(albumModel: AlbumModel) {
        favoriteRepository.addAlbumToFavorites(FavoriteAlbumDto(albumModel.toDto()))
        _dataFlow.updateLoaded { favorites ->
            listOf(albumModel, *favorites.toTypedArray())
                .sortedBy { it.name }
        }
        _events.trySend(Event.Added(albumModel))
    }

    suspend fun removeFromFavorites(albumModel: AlbumModel) {
        favoriteRepository.removeAlbumFromFavorites(FavoriteAlbumDto(albumModel.toDto()))
        _dataFlow.updateLoaded { favorites ->
            favorites.filter { it != albumModel }
        }
        _events.trySend(Event.Removed(albumModel))
    }
}
