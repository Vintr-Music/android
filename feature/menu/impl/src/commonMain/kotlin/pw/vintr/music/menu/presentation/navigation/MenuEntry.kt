package pw.vintr.music.menu.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.menu.presentation.ui.MenuScreen

fun NavGraphBuilder.menuEntry() {
    composable(MenuNavigationScreen.route) {
        MenuScreen()
    }
}
