package pw.vintr.music.albumactionsheet.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AlbumAction {
    PLAY_NEXT,
    ADD_TO_QUEUE,
}
