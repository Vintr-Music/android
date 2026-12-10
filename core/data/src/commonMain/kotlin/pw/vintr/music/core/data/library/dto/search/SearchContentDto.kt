package pw.vintr.music.core.data.library.dto.search

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import pw.vintr.music.core.data.library.dto.album.AlbumDto
import pw.vintr.music.core.data.library.dto.track.TrackDto

@Serializable
data class SearchContentDto(
    @SerialName("artists")
    val artists: List<String> = emptyList(),
    @SerialName("albums")
    val albums: List<AlbumDto> = emptyList(),
    @SerialName("tracks")
    val tracks: List<TrackDto> = emptyList(),
)
