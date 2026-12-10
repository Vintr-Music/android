package pw.vintr.music.server.accesscontrol.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import pw.vintr.music.core.navigation.navArgs.getStringArg
import pw.vintr.music.core.ui.tools.extension.Empty
import pw.vintr.music.server.accesscontrol.presentation.ui.ServerAccessControlScreen

internal fun NavGraphBuilder.serverAccessControlEntry() {
    composable(
        route = ServerAccessControlNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(ServerAccessControlNavigationScreen.ARG_KEY_SERVER_ID) {
                defaultValue = String.Empty
            },
        ),
    ) { entry ->
        val serverId = entry.arguments.getStringArg(
            ServerAccessControlNavigationScreen.ARG_KEY_SERVER_ID,
        )

        ServerAccessControlScreen(serverId = serverId)
    }
}