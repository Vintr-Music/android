package pw.vintr.music.library.presentation.navigation

import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen

data object LibraryNavigationScreen : NavigationScreen {
    override val route: String = "library"
}
