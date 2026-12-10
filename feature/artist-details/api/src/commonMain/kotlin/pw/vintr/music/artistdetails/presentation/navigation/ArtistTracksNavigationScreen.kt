package pw.vintr.music.artistdetails.presentation.navigation

import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class ArtistTracksNavigationScreen(
    val artist: ArtistModel,
    val playingSessionId: String,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(
        ARG_KEY_ARTIST to encodeNavArg(artist),
        ARG_KEY_PLAYING_SESSION_ID to playingSessionId,
    ),
) {
    companion object {
        const val ARG_KEY_ARTIST = "arg-key-artist"
        const val ARG_KEY_PLAYING_SESSION_ID = "arg-key-playing-session-id"
        private const val ROUTE_DESTINATION = "artist-tracks"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_ARTIST, ARG_KEY_PLAYING_SESSION_ID),
        )
    }
}
