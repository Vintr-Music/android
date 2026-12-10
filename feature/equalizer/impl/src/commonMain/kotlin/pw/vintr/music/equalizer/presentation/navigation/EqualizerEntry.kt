package pw.vintr.music.equalizer.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.equalizer.presentation.ui.EqualizerScreen

fun NavGraphBuilder.equalizerEntry() {
    composable(EqualizerNavigationScreen.route) {
        EqualizerScreen()
    }
}
