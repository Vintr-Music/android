package pw.vintr.music.playlist.actionsheet.presentation.entity

import kotlinx.serialization.Serializable
import pw.vintr.music.playlist.common.domain.model.PlaylistModel

@Serializable
data class PlaylistActionSheetInfo(
    val playlist: PlaylistModel,
    val tracksCount: Int,
    val playDurationMillis: Long,
)
