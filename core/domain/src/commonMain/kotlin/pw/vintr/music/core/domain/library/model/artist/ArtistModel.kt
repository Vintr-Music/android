package pw.vintr.music.core.domain.library.model.artist

import kotlinx.serialization.Serializable

@Serializable
data class ArtistModel(
    val name: String,
    val artworkUrl: String = "",
)