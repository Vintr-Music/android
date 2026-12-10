package pw.vintr.music.nowplaying.player.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.nowplaying.player.presentation.ui.NowPlayingScreen

fun NavGraphBuilder.nowPlayingPlayerEntry() {
    composable(NowPlayingNavigationScreen.route) {
        NowPlayingScreen()
    }
}