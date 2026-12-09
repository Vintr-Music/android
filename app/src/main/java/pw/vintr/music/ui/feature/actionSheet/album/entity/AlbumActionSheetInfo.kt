package pw.vintr.music.ui.feature.actionSheet.album.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue
import kotlinx.serialization.Serializable
import pw.vintr.music.core.domain.library.model.album.AlbumModel

@Serializable
@Parcelize
data class AlbumActionSheetInfo(
    val album: @RawValue AlbumModel,
    val tracksCount: Int,
    val playDurationMillis: Long,
) : Parcelable
