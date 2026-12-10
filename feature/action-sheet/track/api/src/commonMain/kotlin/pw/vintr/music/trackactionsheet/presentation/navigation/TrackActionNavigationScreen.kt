package pw.vintr.music.trackactionsheet.presentation.navigation

import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.navigation.navArgs.serializable.encodeNavArg
import pw.vintr.music.core.navigation.screen.ScreenWithArgs
import pw.vintr.music.core.navigation.screen.buildRouteTemplate
import pw.vintr.music.trackactionsheet.domain.model.TrackAction

data class TrackActionNavigationScreen(
    val trackModel: TrackModel,
    val allowedActions: List<TrackAction> = listOf(
        TrackAction.GO_TO_ALBUM,
        TrackAction.GO_TO_ARTIST,
    ),
) : ScreenWithArgs(
    destination = ROUTE_DESTINATION,
    args = mapOf(
        ARG_KEY_TRACK to encodeNavArg(trackModel),
        ARG_KEY_ACTIONS to encodeNavArg(allowedActions),
    )
) {
    companion object {
        const val ARG_KEY_TRACK = "arg-track-model"
        const val ARG_KEY_ACTIONS = "arg-actions"
        private const val ROUTE_DESTINATION = "track-actions"

        val routeTemplate = buildRouteTemplate(
            ROUTE_DESTINATION,
            listOf(ARG_KEY_TRACK, ARG_KEY_ACTIONS)
        )
    }
}
