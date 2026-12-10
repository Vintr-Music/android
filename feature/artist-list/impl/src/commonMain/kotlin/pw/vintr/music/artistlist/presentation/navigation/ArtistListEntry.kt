package pw.vintr.music.artistlist.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.artistlist.presentation.ui.ArtistListScreen

fun NavGraphBuilder.artistListEntry() {
    composable(ArtistListNavigationScreen.route) {
        ArtistListScreen()
    }
}
