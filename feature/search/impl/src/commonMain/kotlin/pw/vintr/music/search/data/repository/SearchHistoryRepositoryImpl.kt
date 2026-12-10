package pw.vintr.music.search.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import pw.vintr.music.search.data.source.SearchHistoryCacheDataSource
import pw.vintr.music.search.data.mapper.toQueries
import pw.vintr.music.search.domain.repository.SearchHistoryRepository

internal class SearchHistoryRepositoryImpl(
    private val searchHistoryCacheDataSource: SearchHistoryCacheDataSource,
) : SearchHistoryRepository {

    override suspend fun saveSearchHistory(history: List<String>) =
        searchHistoryCacheDataSource.saveSearchHistory(history)

    override fun getSearchHistoryFlow(): Flow<List<String>> =
        searchHistoryCacheDataSource
            .getSearchHistoryFlow()
            .map { it?.toQueries().orEmpty() }
}
