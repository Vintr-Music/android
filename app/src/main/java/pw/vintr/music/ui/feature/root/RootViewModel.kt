package pw.vintr.music.ui.feature.root

import androidx.annotation.DrawableRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.R
import pw.vintr.music.core.audio.player.domain.interactor.PlayerInteractor
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStateHolderModel
import pw.vintr.music.core.audio.player.domain.model.state.PlayerStatusModel
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen
import pw.vintr.music.home.presentation.navigation.HomeNavigationScreen
import pw.vintr.music.library.presentation.navigation.LibraryNavigationScreen
import pw.vintr.music.menu.presentation.navigation.MenuNavigationScreen
import pw.vintr.music.search.presentation.navigation.SearchNavigationScreen

sealed interface TabNavigator : NavigatorType {
    data object Home : TabNavigator
    data object Search : TabNavigator
    data object Library : TabNavigator
    data object Menu : TabNavigator
}

sealed class Tab(
    val route: String,
    @DrawableRes
    val iconRes: Int,
    val navigatorType: NavigatorType,
    val rootScreen: NavigationScreen,
) {
    data object Home : Tab(
        route = "home",
        iconRes = R.drawable.ic_home,
        navigatorType = TabNavigator.Home,
        rootScreen = HomeNavigationScreen
    )
    data object Search : Tab(
        route = "search",
        iconRes = R.drawable.ic_search,
        navigatorType = TabNavigator.Search,
        rootScreen = SearchNavigationScreen
    )
    data object Library : Tab(
        route = "library",
        iconRes = R.drawable.ic_library_tab,
        navigatorType = TabNavigator.Library,
        rootScreen = LibraryNavigationScreen
    )
    data object Menu : Tab(
        route = "menu",
        iconRes = R.drawable.ic_profile,
        navigatorType = TabNavigator.Menu,
        rootScreen = MenuNavigationScreen
    )
}

val tabs = listOf(
    Tab.Home,
    Tab.Search,
    Tab.Library,
    Tab.Menu
)

class RootViewModel(
    private val playerInteractor: PlayerInteractor,
) : BaseViewModel() {

    init {
        setNavigatorType(TabNavigator.Home)
    }

    val bottomTabs = MutableStateFlow(tabs).asStateFlow()

    val playerStateFlow = playerInteractor.playerState
        .stateInThis(PlayerStateHolderModel())

    fun setNavigatorType(navigatorType: NavigatorType) {
        navigator.switchNavigatorType(navigatorType)
    }

    fun backToTabStart(navigatorType: NavigatorType) {
        navigator.backToStart(navigatorType)
    }

    fun restoreNavigatorType(route: String) {
        tabs
            .find { it.route == route }
            ?.let { setNavigatorType(it.navigatorType) }
    }

    fun onNowPlayingControlClick(state: PlayerStateHolderModel) {
        when (state.status) {
            PlayerStatusModel.IDLE,
            PlayerStatusModel.PAUSED,
            PlayerStatusModel.LOADING -> {
                playerInteractor.resume()
            }
            PlayerStatusModel.PLAYING -> {
                playerInteractor.pause()
            }
        }
    }

    fun seekToTrack(index: Int) {
        if (playerStateFlow.value.currentTrackIndex != index) {
            playerInteractor.seekToTrack(index, autoPlay = false)
        }
    }
}
