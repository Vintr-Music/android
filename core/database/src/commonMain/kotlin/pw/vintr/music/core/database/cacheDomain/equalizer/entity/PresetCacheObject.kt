package pw.vintr.music.core.database.cacheDomain.equalizer.entity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Preset payload for domain / JSON / @Embedded currentPreset.
 * Queued presets are persisted as [EqualizerPresetEntity] rows.
 */
@Serializable
data class PresetCacheObject(
    @SerialName("number")
    val number: Short = 0,
    @SerialName("name")
    val name: String = "",
)
