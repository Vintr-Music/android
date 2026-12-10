package pw.vintr.music.playlist.actionsheet.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.navArgument
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType
import pw.vintr.music.core.navigation.navGraph.bottomSheet
import pw.vintr.music.playlist.actionsheet.presentation.entity.PlaylistActionSheetInfo
import pw.vintr.music.playlist.actionsheet.presentation.ui.PlaylistActionSheet

internal fun NavGraphBuilder.playlistActionSheetEntry() {
    bottomSheet(
        route = PlaylistActionNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(PlaylistActionNavigationScreen.ARG_KEY_SHEET_INFO) {
                type = serializableNavType<PlaylistActionSheetInfo>()
            },
        ),
    ) { entry ->
        val actionSheetInfo = entry.arguments.getRequiredArg<PlaylistActionSheetInfo>(
            PlaylistActionNavigationScreen.ARG_KEY_SHEET_INFO,
        )
        PlaylistActionSheet(actionSheetInfo)
    }
}
