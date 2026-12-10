package pw.vintr.music.artistdetails.presentation.navigation

import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class ArtistDetailsNavigationScreen(val artist: ArtistModel) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_ARTIST to encodeNavArg(artist))
) {
    companion object {
        const val ARG_KEY_ARTIST = "arg-key-artist"
        private const val ROUTE_DESTINATION = "artist-details"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_ARTIST)
        )
    }
}
