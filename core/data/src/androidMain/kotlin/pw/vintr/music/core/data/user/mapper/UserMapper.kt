package pw.vintr.music.core.data.user.mapper

import pw.vintr.music.core.data.user.dto.UserDto
import pw.vintr.music.core.domain.user.model.UserModel

fun UserDto.toModel() = UserModel(
    id = id,
    login = login,
    firstName = firstName,
    lastName = lastName,
)
