package pw.vintr.music.favorite.presentation.navigation

import pw.vintr.music.core.navigation.screen.Screen as NavigationScreen

data object ArtistFavoriteListNavigationScreen : NavigationScreen {
    override val route: String = "favorite-artists"
}
