package pw.vintr.music.playlist.presentation.navigation

import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen

data object PlaylistListNavigationScreen : NavigationScreen {
    override val route: String = "all-playlists"
}
