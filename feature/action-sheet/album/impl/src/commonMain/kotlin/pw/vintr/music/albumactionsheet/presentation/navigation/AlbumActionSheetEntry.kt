package pw.vintr.music.albumactionsheet.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.navArgument
import pw.vintr.music.albumactionsheet.presentation.entity.AlbumActionSheetInfo
import pw.vintr.music.albumactionsheet.presentation.ui.AlbumActionSheet
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType
import pw.vintr.music.core.navigation.navGraph.bottomSheet

fun NavGraphBuilder.albumActionSheetEntry() {
    bottomSheet(
        route = AlbumActionNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(AlbumActionNavigationScreen.ARG_KEY_SHEET_INFO) {
                type = serializableNavType<AlbumActionSheetInfo>()
            },
        ),
    ) { entry ->
        val actionSheetInfo = entry.arguments.getRequiredArg<AlbumActionSheetInfo>(
            AlbumActionNavigationScreen.ARG_KEY_SHEET_INFO,
        )
        AlbumActionSheet(actionSheetInfo)
    }
}
