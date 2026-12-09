package pw.vintr.music.home.data.model

import com.google.gson.annotations.SerializedName
import pw.vintr.music.core.data.library.dto.album.AlbumDto

data class MainPageItemDto(
    @SerializedName("artist")
    val artist: String,
    @SerializedName("albums")
    val albums: List<AlbumDto>,
)
