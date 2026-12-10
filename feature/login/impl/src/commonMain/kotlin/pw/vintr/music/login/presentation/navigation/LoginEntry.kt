package pw.vintr.music.login.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.login.presentation.ui.LoginScreen

fun NavGraphBuilder.loginEntry() {
    composable(LoginNavigationScreen.route) {
        LoginScreen()
    }
}
