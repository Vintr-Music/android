package pw.vintr.music.root.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.root.presentation.ui.RootScreen

fun NavGraphBuilder.rootEntry() {
    composable(RootNavigationScreen.route) {
        RootScreen()
    }
}
