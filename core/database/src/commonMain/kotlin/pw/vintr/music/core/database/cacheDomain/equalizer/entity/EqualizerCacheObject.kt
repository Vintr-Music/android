package pw.vintr.music.core.database.cacheDomain.equalizer.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Singleton equalizer document.
 * Bands / presets live in child tables; [currentPreset] is @Embedded.
 */
@Entity(tableName = "equalizer")
data class EqualizerCacheObject(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val enabled: Boolean = false,
    @Embedded(prefix = "current_preset_")
    val currentPreset: PresetCacheObject? = null,
) {

    @Ignore
    var bands: List<BandCacheObject> = emptyList()

    @Ignore
    var presets: List<PresetCacheObject> = emptyList()

    constructor(
        bands: List<BandCacheObject> = emptyList(),
        presets: List<PresetCacheObject> = emptyList(),
        currentPreset: PresetCacheObject? = null,
        enabled: Boolean = false,
    ) : this(
        id = SINGLETON_ID,
        enabled = enabled,
        currentPreset = currentPreset,
    ) {
        this.bands = bands
        this.presets = presets
    }

    fun withChildren(
        bands: List<BandCacheObject>,
        presets: List<PresetCacheObject>,
    ): EqualizerCacheObject = copy().also {
        it.bands = bands
        it.presets = presets
    }

    fun toJson(json: Json = EqualizerCacheJsonFormat): String =
        json.encodeToString(EqualizerCacheJson.from(this))

    companion object {
        const val SINGLETON_ID = 0

        fun fromJson(
            raw: String,
            json: Json = EqualizerCacheJsonFormat,
        ): EqualizerCacheObject = json.decodeFromString<EqualizerCacheJson>(raw).toCacheObject()
    }
}

@Serializable
internal data class EqualizerCacheJson(
    @SerialName("enabled")
    val enabled: Boolean = false,
    @SerialName("currentPreset")
    val currentPreset: PresetCacheObject? = null,
    @SerialName("bands")
    val bands: List<BandCacheObject> = emptyList(),
    @SerialName("presets")
    val presets: List<PresetCacheObject> = emptyList(),
) {

    fun toCacheObject() = EqualizerCacheObject(
        bands = bands,
        presets = presets,
        currentPreset = currentPreset,
        enabled = enabled,
    )

    companion object {
        fun from(cacheObject: EqualizerCacheObject) = EqualizerCacheJson(
            enabled = cacheObject.enabled,
            currentPreset = cacheObject.currentPreset,
            bands = cacheObject.bands,
            presets = cacheObject.presets,
        )
    }
}

internal val EqualizerCacheJsonFormat = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}
