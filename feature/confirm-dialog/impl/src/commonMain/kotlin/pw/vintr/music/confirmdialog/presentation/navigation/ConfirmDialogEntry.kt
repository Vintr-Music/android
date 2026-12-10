package pw.vintr.music.confirmdialog.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.navArgument
import pw.vintr.music.confirmdialog.presentation.ui.ConfirmDialog
import pw.vintr.music.core.navigation.dialog.ConfirmDialogData
import pw.vintr.music.core.navigation.dialog.ConfirmDialogNavigationScreen
import pw.vintr.music.core.navigation.navArgs.getRequiredArg
import pw.vintr.music.core.navigation.navArgs.serializable.serializableNavType
import pw.vintr.music.core.navigation.navGraph.extendedDialog

fun NavGraphBuilder.confirmDialogEntry() {
    extendedDialog(
        route = ConfirmDialogNavigationScreen.routeTemplate,
        arguments = listOf(
            navArgument(ConfirmDialogNavigationScreen.ARG_KEY_DATA) {
                type = serializableNavType<ConfirmDialogData>()
            },
        ),
    ) { entry ->
        val dialogData = entry.arguments.getRequiredArg<ConfirmDialogData>(
            ConfirmDialogNavigationScreen.ARG_KEY_DATA,
        )
        ConfirmDialog(data = dialogData)
    }
}
