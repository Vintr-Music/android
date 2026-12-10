package pw.vintr.music.server.invite.presentation.navigation

import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate
import pw.vintr.music.server.common.domain.model.ServerInviteModel

data class ServerInviteDetailsNavigationScreen(
    val invite: ServerInviteModel,
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(ARG_KEY_SERVER_INVITE to encodeNavArg(invite)),
) {
    companion object {
        const val ARG_KEY_SERVER_INVITE = "arg-server-invite"
        private const val ROUTE_DESTINATION = "server-invite-details"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_SERVER_INVITE),
        )
    }
}