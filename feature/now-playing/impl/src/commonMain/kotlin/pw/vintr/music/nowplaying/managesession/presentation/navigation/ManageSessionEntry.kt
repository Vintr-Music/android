package pw.vintr.music.nowplaying.managesession.presentation.navigation

import androidx.navigation.NavGraphBuilder
import pw.vintr.music.core.navigation.navGraph.bottomSheet
import pw.vintr.music.nowplaying.managesession.presentation.ui.ManageSessionScreen

fun NavGraphBuilder.manageSessionEntry() {
    bottomSheet(ManageSessionNavigationScreen.route) {
        ManageSessionScreen()
    }
}