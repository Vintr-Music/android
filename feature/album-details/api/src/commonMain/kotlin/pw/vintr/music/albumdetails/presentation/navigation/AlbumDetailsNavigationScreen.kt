package pw.vintr.music.albumdetails.presentation.navigation

import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class AlbumDetailsNavigationScreen(val album: AlbumModel) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_ALBUM to encodeNavArg(album))
) {
    companion object {
        const val ARG_KEY_ALBUM = "arg-key-album"
        private const val ROUTE_DESTINATION = "album-details"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_ALBUM)
        )
    }
}
