package pw.vintr.music.albumdetails.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import pw.vintr.music.albumdetails.presentation.ui.AlbumDetailsScreen
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType

fun NavGraphBuilder.albumDetailsEntry() {
    composable(
        route = AlbumDetailsNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(AlbumDetailsNavigationScreen.ARG_KEY_ALBUM) {
                type = serializableNavType<AlbumModel>()
            },
        ),
    ) { entry ->
        val album = entry.arguments.getRequiredArg<AlbumModel>(
            AlbumDetailsNavigationScreen.ARG_KEY_ALBUM,
        )
        AlbumDetailsScreen(album = album)
    }
}
