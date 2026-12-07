package pw.vintr.music.data.equalizer.source

import android.content.SharedPreferences
import androidx.core.content.edit
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.EqualizerCacheObject

class EqualizerPreferencesDataSource(
    private val sharedPreferences: SharedPreferences,
) {
    companion object {
        private const val KEY_EQUALIZER = "equalizer"
    }

    fun setEqualizer(equalizerCacheObject: EqualizerCacheObject) {
        sharedPreferences.edit {
            putString(KEY_EQUALIZER, equalizerCacheObject.toJson())
        }
    }

    fun getEqualizer() = sharedPreferences.getString(KEY_EQUALIZER, null)?.let {
        EqualizerCacheObject.fromJson(it)
    }

    fun removeEqualizer() = sharedPreferences.edit { remove(KEY_EQUALIZER) }
}
