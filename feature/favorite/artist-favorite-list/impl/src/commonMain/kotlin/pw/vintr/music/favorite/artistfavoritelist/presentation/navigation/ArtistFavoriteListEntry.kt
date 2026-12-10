package pw.vintr.music.favorite.artistfavoritelist.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.favorite.artistfavoritelist.presentation.ui.ArtistFavoriteListScreen

fun NavGraphBuilder.artistFavoriteListEntry() {
    composable(ArtistFavoriteListNavigationScreen.route) {
        ArtistFavoriteListScreen()
    }
}
