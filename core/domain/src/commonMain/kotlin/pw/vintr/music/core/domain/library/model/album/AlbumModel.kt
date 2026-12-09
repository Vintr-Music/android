package pw.vintr.music.core.domain.library.model.album

import kotlinx.serialization.Serializable
import pw.vintr.music.core.domain.library.model.artist.ArtistModel

@Serializable
data class AlbumModel(
    val artist: ArtistModel,
    val name: String,
    val year: Int?,
    val artworkUrl: String = "",
) {
    val id: String
        get() = artist.name + name + year.toString()

    val artistAndYear: String
        get() = listOf(artist.name, year?.toString().orEmpty())
            .filter { it.isNotEmpty() }
            .joinToString(separator = ", ")
}