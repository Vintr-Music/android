package pw.vintr.music.core.domain.library.model.track

import kotlinx.serialization.Serializable

@Serializable
data class TrackModel(
    val filePath: String,
    val md5: String,
    val format: TrackFormatModel,
    val metadata: TrackMetadataModel,
    val playerUrl: String = "",
    val artworkUrl: String = "",
)