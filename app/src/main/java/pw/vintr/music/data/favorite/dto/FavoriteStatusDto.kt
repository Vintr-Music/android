package pw.vintr.music.data.favorite.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FavoriteStatusDto(
    @SerialName("status")
    val status: Boolean,
)
