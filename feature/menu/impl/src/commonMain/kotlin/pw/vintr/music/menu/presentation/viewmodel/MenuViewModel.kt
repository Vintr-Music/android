package pw.vintr.music.menu.presentation.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pw.vintr.music.confirmdialog.ConfirmDialogLauncher
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.domain.user.model.UserModel
import pw.vintr.music.core.domain.user.useCase.GetProfileUseCase
import pw.vintr.music.core.domain.user.useCase.LogoutUseCase
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen
import pw.vintr.music.core.presentation.base.BaseScreenState
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.menu.AppVersion
import pw.vintr.music.server.accesscontrol.presentation.navigation.ServerAccessControlNavigationScreen
import pw.vintr.music.server.common.domain.model.ServerModel
import pw.vintr.music.server.common.domain.usecase.selection.GetSelectedServerUseCase
import pw.vintr.music.server.selection.presentation.navigation.ServerSelectionNavigationScreen
import pw.vintr.music.settings.presentation.navigation.SettingsNavigationScreen

private object AppLoginNavigationScreen : NavigationScreen {
    override val route: String = "login"
}

internal class MenuViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val getSelectedServerUseCase: GetSelectedServerUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val playerInteractor: PlayerInteractor,
    private val appVersion: AppVersion,
    private val confirmDialogLauncher: ConfirmDialogLauncher,
) : BaseViewModel() {

    private val _screenState = MutableStateFlow<BaseScreenState<MenuScreenData>>(
        value = BaseScreenState.Loading()
    )

    val screenState = _screenState.asStateFlow()

    val versionName: String
        get() = appVersion.name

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
        navigator.forward(SettingsNavigationScreen)
    }

    fun openLogoutDialog() {
        launch {
            confirmDialogLauncher.openLogoutConfirmDialog { logout() }
        }
    }

    private fun logout() {
        launch(Dispatchers.Main) {
            logoutUseCase.invoke()
            playerInteractor.destroySession()

            navigator.replaceAll(
                screen = AppLoginNavigationScreen,
                type = NavigatorType.Root,
                applyNavigatorType = true
            )
        }
    }

    fun openAbout() {
        // TODO: open about
    }
}

internal data class MenuScreenData(
    val user: UserModel,
    val server: ServerModel,
)
