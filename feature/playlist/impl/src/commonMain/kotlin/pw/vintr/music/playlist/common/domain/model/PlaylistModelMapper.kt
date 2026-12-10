package pw.vintr.music.playlist.common.domain.model

import pw.vintr.music.playlist.common.data.dto.PlaylistDto

internal fun PlaylistDto.toModel() = PlaylistModel(
    id = id,
    owner = owner,
    name = name,
    description = description,
    createdAt = createdAt,
)
