package pw.vintr.music.core.domain.library.useCase

import pw.vintr.music.core.domain.library.model.search.SearchContent
import pw.vintr.music.core.domain.library.repository.SearchRepository

class SearchLibraryUseCase(
    private val searchRepository: SearchRepository,
) {
    companion object {
        private const val DEFAULT_LIMIT = 50
        private const val DEFAULT_OFFSET = 0
    }

    suspend fun invoke(query: String): SearchContent = searchRepository
        .searchLibrary(query, DEFAULT_LIMIT, DEFAULT_OFFSET)
}