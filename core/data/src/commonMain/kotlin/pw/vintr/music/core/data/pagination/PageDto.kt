package pw.vintr.music.core.data.pagination

data class PageDto<T>(
    val data: List<T>,
    val count: Int,
)
