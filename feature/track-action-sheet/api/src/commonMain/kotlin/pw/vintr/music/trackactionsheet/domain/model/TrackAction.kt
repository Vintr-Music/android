package pw.vintr.music.trackactionsheet.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TrackAction {
    GO_TO_ALBUM,
    GO_TO_ARTIST,
    PLAY_NEXT,
    ADD_TO_QUEUE,
    ADD_TO_PLAYLIST,
    DELETE_FROM_PLAYLIST;

    companion object {
        val actionsExceptAlbumNavigate = listOf(
            GO_TO_ARTIST,
            PLAY_NEXT,
            ADD_TO_QUEUE,
            ADD_TO_PLAYLIST,
        )
        val actionsExceptArtistNavigate = listOf(
            GO_TO_ALBUM,
            PLAY_NEXT,
            ADD_TO_QUEUE,
            ADD_TO_PLAYLIST,
        )
    }
}
