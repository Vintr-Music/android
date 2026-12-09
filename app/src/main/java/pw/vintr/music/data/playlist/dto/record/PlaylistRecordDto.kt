package pw.vintr.music.data.playlist.dto.record

import com.google.gson.annotations.SerializedName
import pw.vintr.music.core.data.library.dto.track.TrackDto

data class PlaylistRecordDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("playlistId")
    val playlistId: String,
    @SerializedName("ordinal")
    val ordinal: Int,
    @SerializedName("track")
    val track: TrackDto
)
