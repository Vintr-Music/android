package pw.vintr.music.albumactionsheet.presentation.viewmodel

import pw.vintr.music.albumactionsheet.domain.model.AlbumAction
import pw.vintr.music.albumactionsheet.presentation.entity.AlbumActionResult
import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseViewModel

internal class AlbumActionViewModel : BaseViewModel() {

    fun playNext() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = AlbumActionResult.KEY,
            result = AlbumActionResult(AlbumAction.PLAY_NEXT),
        )
    }

    fun addToQueue() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = AlbumActionResult.KEY,
            result = AlbumActionResult(AlbumAction.ADD_TO_QUEUE),
        )
    }
}
