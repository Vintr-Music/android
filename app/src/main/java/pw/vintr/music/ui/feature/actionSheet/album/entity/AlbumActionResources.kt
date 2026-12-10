package pw.vintr.music.ui.feature.actionSheet.album.entity

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import pw.vintr.music.R
import pw.vintr.music.albumactionsheet.domain.model.AlbumAction

@get:DrawableRes
val AlbumAction.iconRes: Int
    get() = when (this) {
        AlbumAction.PLAY_NEXT -> R.drawable.ic_play_next
        AlbumAction.ADD_TO_QUEUE -> R.drawable.ic_add_to_queue
    }

@get:StringRes
val AlbumAction.titleRes: Int
    get() = when (this) {
        AlbumAction.PLAY_NEXT -> R.string.play_next
        AlbumAction.ADD_TO_QUEUE -> R.string.add_to_queue
    }
