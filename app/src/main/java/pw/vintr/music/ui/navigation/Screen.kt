package pw.vintr.music.ui.navigation

import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen

object Screen {

    data object Login : NavigationScreen {
        override val route: String = "login"
    }

    data object Register : NavigationScreen {
        override val route: String = "register"
    }

    data object Root : NavigationScreen {
        override val route: String = "root"
    }

    data object Menu : NavigationScreen {
        override val route: String = "menu"
    }

    data object Settings : NavigationScreen {
        override val route: String = "settings"
    }

    data object Equalizer : NavigationScreen {
        override val route: String = "equalizer"
    }
}