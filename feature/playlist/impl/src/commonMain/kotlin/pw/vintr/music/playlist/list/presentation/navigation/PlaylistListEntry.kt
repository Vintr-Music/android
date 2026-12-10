package pw.vintr.music.playlist.list.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.playlist.list.presentation.ui.PlaylistListScreen

internal fun NavGraphBuilder.playlistListEntry() {
    composable(PlaylistListNavigationScreen.route) {
        PlaylistListScreen()
    }
}
