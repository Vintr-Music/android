package pw.vintr.music.core.navigation.dialog

import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class ConfirmDialogNavigationScreen(
    val data: ConfirmDialogData,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_DATA to encodeNavArg(data)),
) {
    companion object {
        const val ARG_KEY_DATA = "arg-key-data"
        private const val ROUTE_DESTINATION = "dialog-confirm"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_DATA),
        )
    }
}
