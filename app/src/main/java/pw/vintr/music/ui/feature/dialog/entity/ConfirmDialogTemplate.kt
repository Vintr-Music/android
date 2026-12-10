package pw.vintr.music.ui.feature.dialog.entity

import pw.vintr.music.R
import pw.vintr.music.core.navigation.dialog.ConfirmDialogData
import pw.vintr.music.core.navigation.dialog.ConfirmDialogNavigationScreen
import pw.vintr.music.core.navigation.dialog.ConfirmResult
import pw.vintr.music.core.navigation.navResult.ResultListenerHandler
import pw.vintr.music.core.navigation.navigator.Navigator
import pw.vintr.music.core.navigation.navigator.NavigatorType

object ConfirmDialogTemplate {

    fun Navigator.openLogoutConfirmDialog(onLogout: () -> Unit): ResultListenerHandler {
        return forwardWithResult<ConfirmResult>(
            screen = ConfirmDialogNavigationScreen(
                data = ConfirmDialogData.Resource(
                    titleRes = R.string.confirm_logout_title,
                    messageRes = R.string.confirm_logout_description,
                    acceptTextRes = R.string.logout,
                    declineTextRes = R.string.common_cancel,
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

    fun Navigator.openSpeakerPlayConfirmDialog(onPlay: () -> Unit): ResultListenerHandler {
        return forwardWithResult<ConfirmResult>(
            screen = ConfirmDialogNavigationScreen(
                data = ConfirmDialogData.Resource(
                    titleRes = R.string.common_attention,
                    messageRes = R.string.headphones_not_connected_message,
                    acceptTextRes = R.string.common_ok,
                    declineTextRes = R.string.common_cancel,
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
