package pw.vintr.music.playlist.common.domain.usecase

internal class ValidatePlaylistDescriptionUseCase {

    companion object {
        private const val PLAYLIST_DESCRIPTION_MAX_LENGTH = 500
    }

    operator fun invoke(value: String, approvedAction: (String) -> Unit) {
        if (value.length <= PLAYLIST_DESCRIPTION_MAX_LENGTH) {
            approvedAction(value)
        }
    }
}
