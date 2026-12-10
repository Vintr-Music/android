package pw.vintr.music.search.data.source

import kotlinx.coroutines.flow.Flow
import pw.vintr.music.core.database.cacheDomain.search.SearchHistoryDao
import pw.vintr.music.core.database.cacheDomain.search.entity.SearchHistoryCacheObject

internal class SearchHistoryCacheDataSource(
    private val searchHistoryDao: SearchHistoryDao,
) {

    companion object {
        private const val MAX_HISTORY_ITEMS = 20
    }

    suspend fun saveSearchHistory(history: List<String>) {
        val currentQueries = searchHistoryDao.get()?.queries.orEmpty()
        val merged = (history + currentQueries)
            .distinct()
            .take(MAX_HISTORY_ITEMS)

        searchHistoryDao.upsert(
            SearchHistoryCacheObject(queries = merged)
        )
    }

    fun getSearchHistoryFlow(): Flow<SearchHistoryCacheObject?> =
        searchHistoryDao.observe()
}
