package pw.vintr.music.core.database.cacheDomain.search.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Singleton search-history document.
 */
@Entity(tableName = "search_history")
data class SearchHistoryCacheObject(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val queries: List<String> = emptyList(),
) {

    companion object {
        const val SINGLETON_ID = 0
    }
}
