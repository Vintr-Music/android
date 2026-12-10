package pw.vintr.music.library.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import pw.vintr.music.library.presentation.ui.LibraryScreen

fun NavGraphBuilder.libraryEntry() {
    composable(LibraryNavigationScreen.route) {
        LibraryScreen()
    }
}
