package pw.vintr.music.settings.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.settings.presentation.ui.SettingsScreen

fun NavGraphBuilder.settingsEntry() {
    composable(SettingsNavigationScreen.route) {
        SettingsScreen()
    }
}
