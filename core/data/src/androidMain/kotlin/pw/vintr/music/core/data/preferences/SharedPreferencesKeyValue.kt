package pw.vintr.music.core.data.preferences

import android.content.SharedPreferences
import androidx.core.content.edit

class SharedPreferencesKeyValue(
    private val sharedPreferences: SharedPreferences,
) : KeyValuePreferences {

    override fun getString(key: String): String? =
        sharedPreferences.getString(key, null)

    override fun putString(key: String, value: String) {
        sharedPreferences.edit { putString(key, value) }
    }

    override fun remove(key: String) {
        sharedPreferences.edit { remove(key) }
    }
}
