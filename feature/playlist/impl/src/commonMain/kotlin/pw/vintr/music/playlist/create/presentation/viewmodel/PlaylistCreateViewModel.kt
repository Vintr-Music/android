package pw.vintr.music.playlist.create.presentation.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.ui.tools.extension.Empty
import pw.vintr.music.playlist.common.domain.interactor.PlaylistInteractor
import pw.vintr.music.playlist.common.domain.usecase.ValidatePlaylistDescriptionUseCase
import pw.vintr.music.playlist.common.domain.usecase.ValidatePlaylistNameUseCase

internal class PlaylistCreateViewModel(
    private val playlistInteractor: PlaylistInteractor,
    private val validatePlaylistNameUseCase: ValidatePlaylistNameUseCase,
    private val validatePlaylistDescriptionUseCase: ValidatePlaylistDescriptionUseCase,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow(PlaylistCreateScreenState())

    val screenState = _screenState.asStateFlow()

    fun changeName(value: String) {
        validatePlaylistNameUseCase(value) { name ->
            _screenState.update { it.copy(name = name) }
        }
    }

    fun changeDescription(value: String) {
        validatePlaylistDescriptionUseCase(value) { description ->
            _screenState.update { it.copy(description = description) }
        }
    }

    fun createPlaylist() {
        val freezeValue = _screenState.value

        launch(createExceptionHandler()) {
            withLoading(
                setLoadingCallback = { isLoading ->
                    _screenState.update { it.copy(isCreating = isLoading) }
                },
                action = {
                    playlistInteractor.createPlaylist(
                        name = freezeValue.name,
                        description = freezeValue.description,
                    )
                    navigator.back(NavigatorType.Root)
                },
            )
        }
    }
}

internal data class PlaylistCreateScreenState(
    val name: String = String.Empty,
    val description: String = String.Empty,
    val isCreating: Boolean = false,
) {
    val formIsValid: Boolean = name.isNotEmpty()
}
