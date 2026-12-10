package pw.vintr.music.playlist.details.presentation.navigation

import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class PlaylistDetailsNavigationScreen(
    val playlistId: String,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_PLAYLIST_ID to playlistId),
) {
    companion object {
        const val ARG_KEY_PLAYLIST_ID = "arg-key-playlist-id"
        private const val ROUTE_DESTINATION = "playlist-details"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_PLAYLIST_ID),
        )
    }
}
