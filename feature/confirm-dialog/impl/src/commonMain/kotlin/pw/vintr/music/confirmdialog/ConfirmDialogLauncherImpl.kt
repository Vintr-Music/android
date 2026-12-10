package pw.vintr.music.confirmdialog

import org.jetbrains.compose.resources.getString
import pw.vintr.music.core.navigation.dialog.ConfirmDialogData
import pw.vintr.music.core.navigation.dialog.ConfirmDialogNavigationScreen
import pw.vintr.music.core.navigation.dialog.ConfirmResult
import pw.vintr.music.core.navigation.navResult.ResultListenerHandler
import pw.vintr.music.core.navigation.navigator.Navigator
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.feature.confirm.dialog.impl.resources.Res
import pw.vintr.music.feature.confirm.dialog.impl.resources.common_attention
import pw.vintr.music.feature.confirm.dialog.impl.resources.common_cancel
import pw.vintr.music.feature.confirm.dialog.impl.resources.common_ok
import pw.vintr.music.feature.confirm.dialog.impl.resources.confirm_logout_description
import pw.vintr.music.feature.confirm.dialog.impl.resources.confirm_logout_title
import pw.vintr.music.feature.confirm.dialog.impl.resources.headphones_not_connected_message
import pw.vintr.music.feature.confirm.dialog.impl.resources.logout

internal class ConfirmDialogLauncherImpl(
    private val navigator: Navigator,
) : ConfirmDialogLauncher {

    override suspend fun openLogoutConfirmDialog(onLogout: () -> Unit): ResultListenerHandler {
        return navigator.forwardWithResult<ConfirmResult>(
            screen = ConfirmDialogNavigationScreen(
                data = ConfirmDialogData(
                    title = getString(Res.string.confirm_logout_title),
                    message = getString(Res.string.confirm_logout_description),
                    acceptText = getString(Res.string.logout),
                    declineText = getString(Res.string.common_cancel),
                ),
            ),
            type = NavigatorType.Root,
            resultKey = ConfirmResult.KEY,
        ) {
            if (it == ConfirmResult.ACCEPT) {
                onLogout()
            }
        }
    }

    override suspend fun openSpeakerPlayConfirmDialog(onPlay: () -> Unit): ResultListenerHandler {
        return navigator.forwardWithResult<ConfirmResult>(
            screen = ConfirmDialogNavigationScreen(
                data = ConfirmDialogData(
                    title = getString(Res.string.common_attention),
                    message = getString(Res.string.headphones_not_connected_message),
                    acceptText = getString(Res.string.common_ok),
                    declineText = getString(Res.string.common_cancel),
                ),
            ),
            type = NavigatorType.Root,
            resultKey = ConfirmResult.KEY,
        ) {
            if (it == ConfirmResult.ACCEPT) {
                onPlay()
            }
        }
    }
}
