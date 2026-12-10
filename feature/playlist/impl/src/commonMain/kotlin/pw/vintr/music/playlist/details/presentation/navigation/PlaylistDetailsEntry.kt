package pw.vintr.music.playlist.details.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import pw.vintr.music.core.navigation.navArgs.getStringArg
import pw.vintr.music.core.ui.tools.extension.Empty
import pw.vintr.music.playlist.details.presentation.ui.PlaylistDetailsScreen

internal fun NavGraphBuilder.playlistDetailsEntry() {
    composable(
        route = PlaylistDetailsNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(PlaylistDetailsNavigationScreen.ARG_KEY_PLAYLIST_ID) {
                defaultValue = String.Empty
            },
        ),
    ) { entry ->
        val playlistId = entry.arguments.getStringArg(
            PlaylistDetailsNavigationScreen.ARG_KEY_PLAYLIST_ID,
        )

        PlaylistDetailsScreen(playlistId = playlistId)
    }
}
