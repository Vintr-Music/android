package pw.vintr.music.search.domain.interactor

import pw.vintr.music.core.domain.base.BaseInteractor
import pw.vintr.music.search.domain.repository.SearchHistoryRepository

internal class SearchHistoryInteractor(
    private val searchHistoryRepository: SearchHistoryRepository,
) : BaseInteractor() {

    suspend fun saveQuery(query: String) {
        searchHistoryRepository.saveSearchHistory(listOf(query))
    }

    fun getSearchQueryFlow() = searchHistoryRepository.getSearchHistoryFlow()
}
