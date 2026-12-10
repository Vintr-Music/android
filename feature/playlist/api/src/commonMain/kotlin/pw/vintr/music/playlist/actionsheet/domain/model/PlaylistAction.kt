package pw.vintr.music.playlist.actionsheet.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class PlaylistAction {
    PLAY_NEXT,
    ADD_TO_QUEUE,
    EDIT_PLAYLIST,
    DELETE_PLAYLIST,
}
