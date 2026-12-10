package pw.vintr.music.server.selection.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import pw.vintr.music.core.navigation.navArgs.getBooleanArg
import pw.vintr.music.server.selection.presentation.ui.ServerSelectionScreen

internal fun NavGraphBuilder.serverSelectionEntry() {
    composable(
        route = ServerSelectionNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(ServerSelectionNavigationScreen.ARG_IS_INITIALIZE_MODE) {
                defaultValue = true
            },
        ),
    ) { entry ->
        val isInitializeMode = entry.arguments.getBooleanArg(
            ServerSelectionNavigationScreen.ARG_IS_INITIALIZE_MODE,
            default = true,
        )

        ServerSelectionScreen(isInitializeMode = isInitializeMode)
    }
}