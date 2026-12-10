package pw.vintr.music.server.accesscontrol.presentation.navigation

import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate

data class ServerAccessControlNavigationScreen(
    val serverId: String,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_SERVER_ID to serverId),
) {
    companion object {
        const val ARG_KEY_SERVER_ID = "arg-key-server-id"
        private const val ROUTE_DESTINATION = "server-access-control"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_SERVER_ID),
        )
    }
}