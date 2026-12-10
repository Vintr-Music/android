package pw.vintr.music.playlist.common.domain.model

import pw.vintr.music.core.data.library.mapper.toModel
import pw.vintr.music.core.domain.library.model.track.TrackModel
import pw.vintr.music.core.network.NetworkConfig
import pw.vintr.music.playlist.common.data.dto.record.PlaylistRecordDto

internal data class PlaylistRecordModel(
    val id: String,
    val playlistId: String,
    val ordinal: Int,
    val track: TrackModel,
)

internal fun PlaylistRecordDto.toModel() = PlaylistRecordModel(
    id = id,
    playlistId = playlistId,
    ordinal = ordinal,
    track = track.toModel(NetworkConfig.BASE_URL),
)
