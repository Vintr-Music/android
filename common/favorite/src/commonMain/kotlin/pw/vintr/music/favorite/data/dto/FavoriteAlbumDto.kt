package pw.vintr.music.favorite.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pw.vintr.music.core.data.library.dto.album.AlbumDto

@Serializable
data class FavoriteAlbumDto(
    @SerialName("album")
    val album: AlbumDto,
)
