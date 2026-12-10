package pw.vintr.music.albumactionsheet.presentation.navigation

import pw.vintr.music.albumactionsheet.presentation.entity.AlbumActionSheetInfo
import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class AlbumActionNavigationScreen(
    val albumActionSheetInfo: AlbumActionSheetInfo,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_SHEET_INFO to encodeNavArg(albumActionSheetInfo)),
) {
    companion object {
        const val ARG_KEY_SHEET_INFO = "arg-sheet-info"
        private const val ROUTE_DESTINATION = "album-actions"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_SHEET_INFO),
        )
    }
}
