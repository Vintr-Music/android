package pw.vintr.music.trackactionsheet.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.navArgument
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.getRequiredArgList
import pw.vintr.music.core.navigation.navArgs.serializable.serializableListNavType
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType
import pw.vintr.music.core.navigation.navGraph.bottomSheet
import pw.vintr.music.trackactionsheet.domain.model.TrackAction
import pw.vintr.music.trackactionsheet.presentation.ui.TrackActionSheet

fun NavGraphBuilder.trackActionSheetEntry() {
    bottomSheet(
        route = TrackActionNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(TrackActionNavigationScreen.ARG_KEY_TRACK) {
                type = serializableNavType<TrackModel>()
            },
            navArgument(TrackActionNavigationScreen.ARG_KEY_ACTIONS) {
                type = serializableListNavType<TrackAction>()
            },
        ),
    ) { entry ->
        val trackModel = entry.arguments.getRequiredArg<TrackModel>(
            TrackActionNavigationScreen.ARG_KEY_TRACK,
        )
        val allowedOptions = entry.arguments.getRequiredArgList<TrackAction>(
            TrackActionNavigationScreen.ARG_KEY_ACTIONS,
        )
        TrackActionSheet(
            trackModel = trackModel,
            allowedActions = allowedOptions,
        )
    }
}
