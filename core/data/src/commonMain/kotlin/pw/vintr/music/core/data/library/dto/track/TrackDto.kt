package pw.vintr.music.core.data.library.dto.track

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TrackDto(
    @SerialName("filePath")
    val filePath: String,
    @SerialName("format")
    val format: TrackFormatDto,
    @SerialName("md5")
    val md5: String,
    @SerialName("metadata")
    val metadata: TrackMetadataDto,
)
