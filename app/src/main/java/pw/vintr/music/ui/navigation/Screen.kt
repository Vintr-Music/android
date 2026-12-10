package pw.vintr.music.ui.navigation

import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate
import pw.vintr.music.domain.server.model.ServerInviteModel

object Screen {

    data object Login : NavigationScreen {
        override val route: String = "login"
    }

    data object Register : NavigationScreen {
        override val route: String = "register"
    }

    data class SelectServer(
        val usePrimaryMountToolbar: Boolean = true,
    ) : ScreenWithArgs(
        destination = ROUTE_DESTINATION,
        args = mapOf(ARG_IS_INITIALIZE_MODE to usePrimaryMountToolbar.toString())
    ) {
        companion object {
            const val ARG_IS_INITIALIZE_MODE = "arg-is-initialize-mode"
            private const val ROUTE_DESTINATION = "select-server"

            val routeTemplate = buildRouteTemplate(
                ROUTE_DESTINATION,
                listOf(ARG_IS_INITIALIZE_MODE)
            )
        }
    }

    data object ConnectNewServer : NavigationScreen {
        override val route: String = "new-server"
    }

    data class ServerAccessControl(val serverId: String) : ScreenWithArgs(
        destination = ROUTE_DESTINATION,
        args = mapOf(ARG_KEY_SERVER_ID to serverId)
    ) {
        companion object {
            const val ARG_KEY_SERVER_ID = "arg-key-server-id"
            private const val ROUTE_DESTINATION = "server-access-control"

            val routeTemplate = buildRouteTemplate(
                ROUTE_DESTINATION,
                listOf(ARG_KEY_SERVER_ID)
            )
        }
    }

    data class ServerInviteDetails(val invite: ServerInviteModel) : ScreenWithArgs(
        destination = ROUTE_DESTINATION,
        args = mapOf(ARG_KEY_SERVER_INVITE to encodeNavArg(invite))
    ) {
        companion object {
            const val ARG_KEY_SERVER_INVITE = "arg-server-invite"
            private const val ROUTE_DESTINATION = "server-invite-details"

            val routeTemplate = buildRouteTemplate(
                ROUTE_DESTINATION,
                listOf(ARG_KEY_SERVER_INVITE)
            )
        }
    }

    data object Root : NavigationScreen {
        override val route: String = "root"
    }

    data object Menu : NavigationScreen {
        override val route: String = "menu"
    }

    data object Settings : NavigationScreen {
        override val route: String = "settings"
    }

    data object Equalizer : NavigationScreen {
        override val route: String = "equalizer"
    }
}
