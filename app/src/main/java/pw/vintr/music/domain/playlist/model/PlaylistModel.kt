package pw.vintr.music.domain.playlist.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import pw.vintr.music.data.playlist.dto.PlaylistDto
import pw.vintr.music.core.network.NetworkConfig
import pw.vintr.music.core.tools.http.MediaUrlBuilder
import pw.vintr.music.tools.serialization.CalendarSerializer
import java.util.Calendar

@Serializable
@Parcelize
data class PlaylistModel(
    val id: String,
    val owner: String,
    val name: String,
    val description: String,
    @Serializable(with = CalendarSerializer::class)
    val createdAt: Calendar,
    val artworkUrl: String = MediaUrlBuilder.artworkForPlaylist(NetworkConfig.BASE_URL, id),
) : Parcelable

fun PlaylistDto.toModel() = PlaylistModel(
    id = id,
    owner = owner,
    name = name,
    description = description,
    createdAt = Calendar.getInstance().apply {
        set(Calendar.MILLISECOND, createdAt.toInt())
    },
)
