package pw.vintr.music.ui.feature.menu

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.server.accesscontrol.presentation.navigation.ServerAccessControlNavigationScreen
import pw.vintr.music.server.common.domain.model.ServerModel
import pw.vintr.music.server.common.domain.usecase.selection.GetSelectedServerUseCase
import pw.vintr.music.server.selection.presentation.navigation.ServerSelectionNavigationScreen
import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.core.domain.user.useCase.GetProfileUseCase
import pw.vintr.music.core.domain.user.useCase.LogoutUseCase
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.ui.feature.dialog.entity.ConfirmDialogTemplate.openLogoutConfirmDialog
import pw.vintr.music.core.navigation.dialog.ConfirmResult
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.ui.navigation.Screen

class MenuViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val getSelectedServerUseCase: GetSelectedServerUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val playerInteractor: PlayerInteractor,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow<BaseScreenState<MenuScreenData>>(
        value = BaseScreenState.Loading()
    )

    val screenState = _screenState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        _screenState.loadWithStateHandling {
            val user = getProfileUseCase.invoke()
            val server = getSelectedServerUseCase.invoke()

            MenuScreenData(
                user = user,
                server = server
            )
        }
    }

    fun openServerSelection() {
        navigator.switchNavigatorType(NavigatorType.Root)
        navigator.forward(ServerSelectionNavigationScreen(usePrimaryMountToolbar = false))
    }

    fun openAccessControl(server: ServerModel) {
        navigator.switchNavigatorType(NavigatorType.Root)
        navigator.forward(ServerAccessControlNavigationScreen(server.id))
    }

    fun openSettings() {
        navigator.forward(Screen.Settings)
    }

    fun openLogoutDialog() {
        handleResult(ConfirmResult.KEY) {
            navigator.openLogoutConfirmDialog { logout() }
        }
    }

    private fun logout() {
        launch(Dispatchers.Main) {
            logoutUseCase.invoke()
            playerInteractor.destroySession()

            navigator.replaceAll(
                screen = Screen.Login,
                type = NavigatorType.Root,
                applyNavigatorType = true
            )
        }
    }

    fun openAbout() {
        // TODO: open about
    }
}

data class MenuScreenData(
    val user: UserModel,
    val server: ServerModel
)
