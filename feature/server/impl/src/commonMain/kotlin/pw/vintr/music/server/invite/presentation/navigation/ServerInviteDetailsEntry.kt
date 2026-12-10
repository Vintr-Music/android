package pw.vintr.music.server.invite.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.navArgument
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType
import pw.vintr.music.core.navigation.navGraph.bottomSheet
import pw.vintr.music.server.common.domain.model.ServerInviteModel
import pw.vintr.music.server.invite.presentation.ui.ServerInviteDetailsBottomSheet

internal fun NavGraphBuilder.serverInviteDetailsEntry() {
    bottomSheet(
        route = ServerInviteDetailsNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(ServerInviteDetailsNavigationScreen.ARG_KEY_SERVER_INVITE) {
                type = serializableNavType<ServerInviteModel>()
            },
        ),
    ) { entry ->
        val invite = entry.arguments.getRequiredArg<ServerInviteModel>(
            ServerInviteDetailsNavigationScreen.ARG_KEY_SERVER_INVITE,
        )
        ServerInviteDetailsBottomSheet(invite = invite)
    }
}
