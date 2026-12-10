package pw.vintr.music.server.selection.presentation.navigation

import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class ServerSelectionNavigationScreen(
    val usePrimaryMountToolbar: Boolean = true,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_IS_INITIALIZE_MODE to usePrimaryMountToolbar.toString()),
) {
    companion object {
        const val ARG_IS_INITIALIZE_MODE = "arg-is-initialize-mode"
        private const val ROUTE_DESTINATION = "select-server"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_IS_INITIALIZE_MODE),
        )
    }
}