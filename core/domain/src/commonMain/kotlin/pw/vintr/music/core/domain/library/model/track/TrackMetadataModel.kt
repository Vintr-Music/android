package pw.vintr.music.core.domain.library.model.track

import kotlinx.serialization.Serializable
import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.model.artist.ArtistModel

@Serializable
data class TrackMetadataModel(
    val album: String,
    val artists: List<ArtistModel>,
    val genre: List<String>,
    val title: String,
    val number: Int,
    val year: Int?,
    val albumModel: AlbumModel,
) {
    val artist: String
        get() = artists.joinToString(separator = ", ") { it.name }
}