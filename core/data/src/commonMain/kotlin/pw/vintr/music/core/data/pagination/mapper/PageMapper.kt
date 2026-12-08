package pw.vintr.music.core.data.pagination.mapper

import pw.vintr.music.core.data.pagination.PageDto
import pw.vintr.music.core.domain.pagination.model.PageModel

fun <T, U> PageDto<T>.toModel(mapper: (T) -> U) = PageModel(
    data = data.map(mapper),
    count = count,
)
