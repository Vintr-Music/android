package pw.vintr.music.core.audio.equalizer.data.source

import pw.vintr.music.core.data.preferences.KeyValuePreferences
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.EqualizerCacheObject

class EqualizerPreferencesDataSource(
    private val preferences: KeyValuePreferences,
) {
    companion object {
        private const val KEY_EQUALIZER = "equalizer"
    }

    fun setEqualizer(equalizerCacheObject: EqualizerCacheObject) {
        preferences.putString(KEY_EQUALIZER, equalizerCacheObject.toJson())
    }

    fun getEqualizer(): EqualizerCacheObject? =
        preferences.getString(KEY_EQUALIZER)?.let(EqualizerCacheObject::fromJson)

    fun removeEqualizer() {
        preferences.remove(KEY_EQUALIZER)
    }
}