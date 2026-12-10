package pw.vintr.music.register.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.register.presentation.ui.RegisterScreen

fun NavGraphBuilder.registerEntry() {
    composable(RegisterNavigationScreen.route) {
        RegisterScreen()
    }
}
