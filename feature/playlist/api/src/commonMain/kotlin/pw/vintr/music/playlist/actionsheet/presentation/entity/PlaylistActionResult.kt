package pw.vintr.music.playlist.actionsheet.presentation.entity

import pw.vintr.music.playlist.actionsheet.domain.model.PlaylistAction

data class PlaylistActionResult(
    val action: PlaylistAction,
) {
    companion object {
        const val KEY = "playlist-action-result"
    }
}
