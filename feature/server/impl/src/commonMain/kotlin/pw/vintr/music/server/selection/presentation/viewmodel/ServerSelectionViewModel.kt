package pw.vintr.music.server.selection.presentation.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.presentation.extension.updateLoaded
import pw.vintr.music.core.presentation.extension.withLoaded
import pw.vintr.music.server.accesscontrol.presentation.navigation.ServerAccessControlNavigationScreen
import pw.vintr.music.server.common.domain.model.ServerModel
import pw.vintr.music.server.common.domain.usecase.list.GetServerListUseCase
import pw.vintr.music.server.common.domain.usecase.selection.GetSelectedServerUseCase
import pw.vintr.music.server.common.domain.usecase.selection.SelectServerUseCase
import pw.vintr.music.server.connectnew.presentation.navigation.ConnectNewServerNavigationScreen
import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen
import pw.vintr.music.server.connectnew.presentation.viewmodel.ConnectNewServerResult

private object AppRootNavigationScreen : NavigationScreen {
    override val route: String = "root"
}

internal class ServerSelectionViewModel(
    private val getServerListUseCase: GetServerListUseCase,
    private val getSelectedServerUseCase: GetSelectedServerUseCase,
    private val selectServerUseCase: SelectServerUseCase,
    private val playerInteractor: PlayerInteractor,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow<BaseScreenState<ServerSelectionScreenData>>(
        value = BaseScreenState.Loading(),
    )

    val screenState = _screenState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        _screenState.loadWithStateHandling {
            val selectedServer = runCatching { getSelectedServerUseCase.invoke() }
                .getOrNull()

            ServerSelectionScreenData(
                servers = getServerListUseCase.invoke(),
                selection = selectedServer,
                savedSelection = selectedServer,
            )
        }
    }

    fun openAccessControl(server: ServerModel) {
        navigator.switchNavigatorType(NavigatorType.Root)
        navigator.forward(ServerAccessControlNavigationScreen(server.id))
    }

    fun selectServer(server: ServerModel) {
        _screenState.updateLoaded { it.copy(selection = server) }
    }

    fun confirmSelection() {
        launch(Dispatchers.Main) {
            _screenState.withLoaded { state ->
                state.selection?.let { server ->
                    playerInteractor.destroySession()
                    selectServerUseCase.invoke(server)
                    navigator.replaceAll(AppRootNavigationScreen, type = NavigatorType.Root)
                }
            }
        }
    }

    fun openAddNewServer() {
        handleResult(ConnectNewServerResult.KEY) {
            navigator.forwardWithResult(
                screen = ConnectNewServerNavigationScreen,
                resultKey = ConnectNewServerResult.KEY,
                resultCallback = ::handleConnectNewServerResult,
            )
        }
    }

    private fun handleConnectNewServerResult(result: ConnectNewServerResult) {
        _screenState.updateLoaded {
            it.copy(
                servers = listOf(
                    *it.servers.toTypedArray(),
                    result.connectedServer,
                ),
                selection = result.connectedServer,
            )
        }
    }
}

internal data class ServerSelectionScreenData(
    val servers: List<ServerModel>,
    val selection: ServerModel? = null,
    val savedSelection: ServerModel? = null,
) {
    val formIsValid = selection != savedSelection
}