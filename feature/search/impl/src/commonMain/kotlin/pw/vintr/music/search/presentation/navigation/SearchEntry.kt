package pw.vintr.music.search.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.search.presentation.ui.SearchScreen

fun NavGraphBuilder.searchEntry() {
    composable(SearchNavigationScreen.route) {
        SearchScreen()
    }
}
