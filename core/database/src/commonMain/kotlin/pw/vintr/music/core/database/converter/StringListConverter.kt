package pw.vintr.music.core.database.converter

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Stores nested [List]<[String]> as a JSON TEXT column.
 */
internal class StringListConverter {

    private val json = Json

    @TypeConverter
    fun fromList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return json.decodeFromString(value)
    }
}
