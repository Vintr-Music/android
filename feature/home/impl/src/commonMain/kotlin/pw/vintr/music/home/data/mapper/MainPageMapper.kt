package pw.vintr.music.home.data.mapper

import pw.vintr.music.core.data.library.mapper.toModel
import pw.vintr.music.home.data.model.MainPageItemDto
import pw.vintr.music.home.domain.model.MainPageItemModel

internal fun MainPageItemDto.toModel(baseUrl: String) = MainPageItemModel(
    artist = artist,
    albums = albums.map { it.toModel(baseUrl) },
)
