package pw.vintr.music.favorite.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FavoriteArtistDto(
    @SerialName("artist")
    val artist: String,
)
