package pw.vintr.music.playlist.actionsheet.presentation.viewmodel

import pw.vintr.music.core.navigation.navigator.NavigatorType
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.playlist.actionsheet.domain.model.PlaylistAction
import pw.vintr.music.playlist.actionsheet.presentation.entity.PlaylistActionResult

internal class PlaylistActionViewModel : BaseViewModel() {

    fun playNext() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = PlaylistActionResult.KEY,
            result = PlaylistActionResult(PlaylistAction.PLAY_NEXT),
        )
    }

    fun addToQueue() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = PlaylistActionResult.KEY,
            result = PlaylistActionResult(PlaylistAction.ADD_TO_QUEUE),
        )
    }

    fun editPlaylist() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = PlaylistActionResult.KEY,
            result = PlaylistActionResult(PlaylistAction.EDIT_PLAYLIST),
        )
    }

    fun deletePlaylist() {
        navigator.back(
            type = NavigatorType.Root,
            resultKey = PlaylistActionResult.KEY,
            result = PlaylistActionResult(PlaylistAction.DELETE_PLAYLIST),
        )
    }
}
