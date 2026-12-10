package pw.vintr.music.settings.presentation.navigation

import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen

data object SettingsNavigationScreen : NavigationScreen {
    override val route: String = "settings"
}
