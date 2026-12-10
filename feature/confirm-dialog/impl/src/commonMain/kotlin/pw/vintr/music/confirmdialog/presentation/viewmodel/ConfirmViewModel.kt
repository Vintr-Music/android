package pw.vintr.music.confirmdialog.presentation.viewmodel

import pw.vintr.music.core.navigation.dialog.ConfirmResult
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseViewModel

internal class ConfirmViewModel : BaseViewModel() {

    fun accept() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = ConfirmResult.KEY,
            result = ConfirmResult.ACCEPT,
        )
    }

    fun decline() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = ConfirmResult.KEY,
            result = ConfirmResult.DECLINE,
        )
    }
}
