package pw.vintr.music.nowplaying.player.presentation.navigation

import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen

data object NowPlayingNavigationScreen : NavigationScreen {
    override val route: String = "now-playing"
}
