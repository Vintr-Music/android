package pw.vintr.music.core.data.library.dto.track

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TrackFormatDto(
    @SerialName("bitrate")
    val bitrate: Double,
    @SerialName("codec")
    val codec: String? = null,
    @SerialName("codecProfile")
    val codecProfile: String? = null,
    @SerialName("container")
    val container: String? = null,
    @SerialName("duration")
    val duration: Double,
    @SerialName("lossless")
    val lossless: Boolean,
    @SerialName("numberOfChannels")
    val numberOfChannels: Int,
    @SerialName("sampleRate")
    val sampleRate: Int,
    @SerialName("tagTypes")
    val tagTypes: List<String>? = null,
    @SerialName("tool")
    val tool: String? = null,
)
