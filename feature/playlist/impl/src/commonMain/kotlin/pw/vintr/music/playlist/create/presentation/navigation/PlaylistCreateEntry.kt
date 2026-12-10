package pw.vintr.music.playlist.create.presentation.navigation

import androidx.navigation.NavGraphBuilder
import pw.vintr.music.core.navigation.navGraph.bottomSheet
import pw.vintr.music.playlist.create.presentation.ui.PlaylistCreateScreen

internal fun NavGraphBuilder.playlistCreateEntry() {
    bottomSheet(PlaylistCreateNavigationScreen.route) {
        PlaylistCreateScreen()
    }
}
