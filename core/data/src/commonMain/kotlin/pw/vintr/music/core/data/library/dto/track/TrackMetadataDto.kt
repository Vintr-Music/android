package pw.vintr.music.core.data.library.dto.track

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TrackMetadataDto(
    @SerialName("album")
    val album: String? = null,
    @SerialName("artist")
    val artist: String? = null,
    @SerialName("artists")
    val artists: List<String>? = null,
    @SerialName("genre")
    val genre: List<String>? = null,
    @SerialName("title")
    val title: String? = null,
    @SerialName("track")
    val track: TrackNumberDto = TrackNumberDto(),
    @SerialName("year")
    val year: Int? = null,
)
