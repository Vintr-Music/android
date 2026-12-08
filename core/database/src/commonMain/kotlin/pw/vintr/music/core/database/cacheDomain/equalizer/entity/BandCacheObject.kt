package pw.vintr.music.core.database.cacheDomain.equalizer.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One equalizer band belonging to the singleton equalizer document.
 */
@Serializable
@Entity(
    tableName = "equalizer_band",
    foreignKeys = [
        ForeignKey(
            entity = EqualizerCacheObject::class,
            parentColumns = ["id"],
            childColumns = ["equalizerId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["equalizerId", "position"]),
    ],
)
data class BandCacheObject(
    @PrimaryKey(autoGenerate = true)
    val rowId: Long = 0,
    @ColumnInfo(index = true)
    val equalizerId: Int = EqualizerCacheObject.SINGLETON_ID,
    val position: Int = 0,
    @SerialName("number")
    val number: Short = 0,
    @SerialName("centerFrequency")
    val centerFrequency: Int = 0,
    @SerialName("lowerLevel")
    val lowerLevel: Int = 0,
    @SerialName("upperLevel")
    val upperLevel: Int = 0,
    @SerialName("currentLevel")
    val currentLevel: Int = 0,
)
