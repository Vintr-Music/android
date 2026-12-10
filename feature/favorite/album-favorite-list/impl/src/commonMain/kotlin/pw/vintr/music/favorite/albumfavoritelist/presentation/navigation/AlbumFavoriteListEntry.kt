package pw.vintr.music.favorite.albumfavoritelist.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.favorite.albumfavoritelist.presentation.ui.AlbumFavoriteListScreen

fun NavGraphBuilder.albumFavoriteListEntry() {
    composable(AlbumFavoriteListNavigationScreen.route) {
        AlbumFavoriteListScreen()
    }
}
