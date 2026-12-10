package pw.vintr.music.albumactionsheet.presentation.entity

import kotlinx.serialization.Serializable
import pw.vintr.music.core.domain.library.model.album.AlbumModel

@Serializable
data class AlbumActionSheetInfo(
    val album: AlbumModel,
    val tracksCount: Int,
    val playDurationMillis: Long,
)
