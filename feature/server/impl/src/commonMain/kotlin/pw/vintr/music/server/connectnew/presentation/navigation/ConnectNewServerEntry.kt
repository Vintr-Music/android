package pw.vintr.music.server.connectnew.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.server.connectnew.presentation.ui.ConnectNewServerScreen

internal fun NavGraphBuilder.connectNewServerEntry() {
    composable(ConnectNewServerNavigationScreen.route) {
        ConnectNewServerScreen()
    }
}
