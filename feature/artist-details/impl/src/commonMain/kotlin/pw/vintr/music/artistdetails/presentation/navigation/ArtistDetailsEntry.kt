package pw.vintr.music.artistdetails.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import pw.vintr.music.artistdetails.presentation.ui.ArtistDetailsScreen
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType

internal fun NavGraphBuilder.artistDetailsEntry() {
    composable(
        route = ArtistDetailsNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(ArtistDetailsNavigationScreen.ARG_KEY_ARTIST) {
                type = serializableNavType<ArtistModel>()
            },
        ),
    ) { entry ->
        val artist = entry.arguments.getRequiredArg<ArtistModel>(
            ArtistDetailsNavigationScreen.ARG_KEY_ARTIST,
        )
        ArtistDetailsScreen(artist = artist)
    }
}
