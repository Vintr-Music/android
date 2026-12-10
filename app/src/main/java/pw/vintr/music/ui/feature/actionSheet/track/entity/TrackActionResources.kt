package pw.vintr.music.ui.feature.actionSheet.track.entity

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import pw.vintr.music.R
import pw.vintr.music.trackactionsheet.domain.model.TrackAction

@get:DrawableRes
val TrackAction.iconRes: Int
    get() = when (this) {
        TrackAction.GO_TO_ALBUM -> R.drawable.ic_album
        TrackAction.GO_TO_ARTIST -> R.drawable.ic_artist
        TrackAction.PLAY_NEXT -> R.drawable.ic_play_next
        TrackAction.ADD_TO_QUEUE -> R.drawable.ic_add_to_queue
        TrackAction.ADD_TO_PLAYLIST -> R.drawable.ic_add_to_playlist
        TrackAction.DELETE_FROM_PLAYLIST -> R.drawable.ic_delete
    }

@get:StringRes
val TrackAction.titleRes: Int
    get() = when (this) {
        TrackAction.GO_TO_ALBUM -> R.string.open_album
        TrackAction.GO_TO_ARTIST -> R.string.open_artist
        TrackAction.PLAY_NEXT -> R.string.play_next
        TrackAction.ADD_TO_QUEUE -> R.string.add_to_queue
        TrackAction.ADD_TO_PLAYLIST -> R.string.playlist_add
        TrackAction.DELETE_FROM_PLAYLIST -> R.string.playlist_delete_track
    }
