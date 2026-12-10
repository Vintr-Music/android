package pw.vintr.music.search.domain.repository

import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    suspend fun saveSearchHistory(history: List<String>)
    fun getSearchHistoryFlow(): Flow<List<String>>
}
