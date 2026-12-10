package pw.vintr.music.artistlist.presentation.navigation

import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen

data object ArtistListNavigationScreen : NavigationScreen {
    override val route: String = "all-artists"
}
