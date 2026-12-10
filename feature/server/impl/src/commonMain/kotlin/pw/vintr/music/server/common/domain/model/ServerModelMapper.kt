package pw.vintr.music.server.common.domain.model

import pw.vintr.music.server.common.data.dto.ServerDto
import pw.vintr.music.server.common.data.dto.ServerInviteDto

internal fun ServerDto.toModel(haveAccessControl: Boolean = false) = ServerModel(
    id = id,
    name = name,
    owner = owner,
    users = users,
    haveAccessControl = haveAccessControl,
)

internal fun ServerInviteDto.toModel() = ServerInviteModel(
    id = id,
    server = server.toModel(haveAccessControl = true),
    code = code,
    isUnlimited = isUnlimited,
    expiry = parseInviteExpiryToMillis(expiry),
)