package pw.vintr.music.core.domain.pagination.model

data class PageModel<T>(
    val data: List<T>,
    val count: Int,
)
