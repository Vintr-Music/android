package pw.vintr.music.playlist.list.presentation.navigation

import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen

data object PlaylistListNavigationScreen : NavigationScreen {
    override val route: String = "all-playlists"
}
