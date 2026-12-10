package pw.vintr.music.playlist.addtrack.presentation.navigation

import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class PlaylistAddTrackNavigationScreen(
    val trackId: String,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_TRACK_ID to trackId),
) {
    companion object {
        const val ARG_KEY_TRACK_ID = "arg-key-track-id"
        private const val ROUTE_DESTINATION = "playlist-add-track"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_TRACK_ID),
        )
    }
}
