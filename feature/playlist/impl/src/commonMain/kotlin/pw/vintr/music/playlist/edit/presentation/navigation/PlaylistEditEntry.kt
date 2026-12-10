package pw.vintr.music.playlist.edit.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.navArgument
import pw.vintr.music.core.navigation.navArgs.getStringArg
import pw.vintr.music.core.navigation.navGraph.bottomSheet
import pw.vintr.music.core.ui.tools.extension.Empty
import pw.vintr.music.playlist.edit.presentation.ui.PlaylistEditScreen

internal fun NavGraphBuilder.playlistEditEntry() {
    bottomSheet(
        route = PlaylistEditNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(PlaylistEditNavigationScreen.ARG_KEY_PLAYLIST_ID) {
                defaultValue = String.Empty
            },
        ),
    ) { entry ->
        val playlistId = entry.arguments.getStringArg(
            PlaylistEditNavigationScreen.ARG_KEY_PLAYLIST_ID,
        )
        PlaylistEditScreen(playlistId)
    }
}
