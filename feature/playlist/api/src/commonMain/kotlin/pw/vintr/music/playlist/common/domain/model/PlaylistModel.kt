package pw.vintr.music.playlist.common.domain.model

import kotlinx.serialization.Serializable
import pw.vintr.music.core.network.NetworkConfig
import pw.vintr.music.core.tools.http.MediaUrlBuilder

@Serializable
data class PlaylistModel(
    val id: String,
    val owner: String,
    val name: String,
    val description: String,
    val createdAt: Long,
    val artworkUrl: String = MediaUrlBuilder.artworkForPlaylist(NetworkConfig.BASE_URL, id),
)
