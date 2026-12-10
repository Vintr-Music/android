package pw.vintr.music.home.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pw.vintr.music.core.data.library.dto.album.AlbumDto

@Serializable
internal data class MainPageItemDto(
    @SerialName("artist")
    val artist: String,
    @SerialName("albums")
    val albums: List<AlbumDto> = emptyList(),
)
