package pw.vintr.music.core.domain.library.model.track

import kotlinx.serialization.Serializable
import pw.vintr.music.core.tools.format.DurationFormat

@Serializable
data class TrackFormatModel(
    val bitrate: Double,
    val codec: String,
    val codecProfile: String,
    val container: String,
    val duration: Double,
    val lossless: Boolean,
    val numberOfChannels: Int,
    val sampleRate: Int,
    val tagTypes: List<String>,
    val tool: String,
) {
    val durationFormat: String
        get() = DurationFormat.formatSeconds(duration.toLong())

    val bitrateFormat: String
        get() = (bitrate / 1000).toInt().toString()
}