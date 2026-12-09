package pw.vintr.music.home.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.home.presentation.ui.HomeScreen

fun NavGraphBuilder.homeEntry() {
    composable(HomeNavigationScreen.route) {
        HomeScreen()
    }
}
