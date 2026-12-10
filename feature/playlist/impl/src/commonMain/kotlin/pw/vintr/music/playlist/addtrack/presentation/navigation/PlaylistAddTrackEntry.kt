package pw.vintr.music.playlist.addtrack.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.navArgument
import pw.vintr.music.core.navigation.navArgs.getStringArg
import pw.vintr.music.core.navigation.navGraph.bottomSheet
import pw.vintr.music.core.ui.tools.extension.Empty
import pw.vintr.music.playlist.addtrack.presentation.ui.PlaylistAddTrackScreen

internal fun NavGraphBuilder.playlistAddTrackEntry() {
    bottomSheet(
        route = PlaylistAddTrackNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(PlaylistAddTrackNavigationScreen.ARG_KEY_TRACK_ID) {
                defaultValue = String.Empty
            },
        ),
    ) { entry ->
        val trackId = entry.arguments.getStringArg(
            PlaylistAddTrackNavigationScreen.ARG_KEY_TRACK_ID,
        )
        PlaylistAddTrackScreen(trackId)
    }
}
