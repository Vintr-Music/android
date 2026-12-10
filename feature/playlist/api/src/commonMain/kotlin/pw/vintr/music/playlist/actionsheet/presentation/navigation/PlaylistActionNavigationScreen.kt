package pw.vintr.music.playlist.actionsheet.presentation.navigation

import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate
import pw.vintr.music.playlist.actionsheet.presentation.entity.PlaylistActionSheetInfo

data class PlaylistActionNavigationScreen(
    val playlistActionSheetInfo: PlaylistActionSheetInfo,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_SHEET_INFO to encodeNavArg(playlistActionSheetInfo)),
) {
    companion object {
        const val ARG_KEY_SHEET_INFO = "arg-sheet-info"
        private const val ROUTE_DESTINATION = "playlist-actions"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_SHEET_INFO),
        )
    }
}
