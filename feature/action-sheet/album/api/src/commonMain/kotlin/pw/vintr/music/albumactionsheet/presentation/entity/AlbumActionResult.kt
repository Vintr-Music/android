package pw.vintr.music.albumactionsheet.presentation.entity

import pw.vintr.music.albumactionsheet.domain.model.AlbumAction

data class AlbumActionResult(
    val action: AlbumAction,
) {
    companion object {
        const val KEY = "album-action-result"
    }
}
