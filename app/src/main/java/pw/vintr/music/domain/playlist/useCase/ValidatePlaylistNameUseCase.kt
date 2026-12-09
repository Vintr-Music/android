package pw.vintr.music.domain.playlist.useCase

class ValidatePlaylistNameUseCase {

    companion object {
        private const val PLAYLIST_NAME_MAX_LENGTH = 30
    }

    operator fun invoke(value: String, approvedAction: (String) -> Unit) {
        if (value.length <= PLAYLIST_NAME_MAX_LENGTH) {
            approvedAction(value)
        }
    }
}
