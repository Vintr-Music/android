package pw.vintr.music.root.presentation.navigation

import org.jetbrains.compose.resources.DrawableResource
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen
import pw.vintr.music.feature.root.impl.resources.Res
import pw.vintr.music.feature.root.impl.resources.ic_home
import pw.vintr.music.feature.root.impl.resources.ic_library_tab
import pw.vintr.music.feature.root.impl.resources.ic_profile
import pw.vintr.music.feature.root.impl.resources.ic_search
import pw.vintr.music.home.presentation.navigation.HomeNavigationScreen
import pw.vintr.music.library.presentation.navigation.LibraryNavigationScreen
import pw.vintr.music.menu.presentation.navigation.MenuNavigationScreen
import pw.vintr.music.search.presentation.navigation.SearchNavigationScreen

internal sealed interface TabNavigator : NavigatorType {
    data object Home : TabNavigator
    data object Search : TabNavigator
    data object Library : TabNavigator
    data object Menu : TabNavigator
}

internal sealed class Tab(
    val route: String,
    val icon: DrawableResource,
    val navigatorType: NavigatorType,
    val rootScreen: NavigationScreen,
) {
    data object Home : Tab(
        route = "home",
        icon = Res.drawable.ic_home,
        navigatorType = TabNavigator.Home,
        rootScreen = HomeNavigationScreen,
    )

    data object Search : Tab(
        route = "search",
        icon = Res.drawable.ic_search,
        navigatorType = TabNavigator.Search,
        rootScreen = SearchNavigationScreen,
    )

    data object Library : Tab(
        route = "library",
        icon = Res.drawable.ic_library_tab,
        navigatorType = TabNavigator.Library,
        rootScreen = LibraryNavigationScreen,
    )

    data object Menu : Tab(
        route = "menu",
        icon = Res.drawable.ic_profile,
        navigatorType = TabNavigator.Menu,
        rootScreen = MenuNavigationScreen,
    )
}

internal val tabs = listOf(
    Tab.Home,
    Tab.Search,
    Tab.Library,
    Tab.Menu,
)
