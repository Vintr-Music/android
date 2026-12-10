package pw.vintr.music.artistdetails.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import pw.vintr.music.artistdetails.presentation.ui.ArtistTracksScreen
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.getStringArg
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType
import pw.vintr.music.core.ui.tools.extension.Empty

internal fun NavGraphBuilder.artistTracksEntry() {
    composable(
        route = ArtistTracksNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(ArtistTracksNavigationScreen.ARG_KEY_ARTIST) {
                type = serializableNavType<ArtistModel>()
            },
            navArgument(ArtistTracksNavigationScreen.ARG_KEY_PLAYING_SESSION_ID) {
                defaultValue = String.Empty
            },
        ),
    ) { entry ->
        val artist = entry.arguments.getRequiredArg<ArtistModel>(
            ArtistTracksNavigationScreen.ARG_KEY_ARTIST,
        )
        val playingSessionId = entry.arguments.getStringArg(
            ArtistTracksNavigationScreen.ARG_KEY_PLAYING_SESSION_ID,
        )
        ArtistTracksScreen(
            artist = artist,
            playingSessionId = playingSessionId,
        )
    }
}
