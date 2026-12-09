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

    override fun getInt(key: String, defaultValue: Int): Int =
        sharedPreferences.getInt(key, defaultValue)

    override fun putInt(key: String, value: Int) {
        sharedPreferences.edit { putInt(key, value) }
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        sharedPreferences.getBoolean(key, defaultValue)

    override fun putBoolean(key: String, value: Boolean) {
        sharedPreferences.edit { putBoolean(key, value) }
    }

    override fun remove(key: String) {
        sharedPreferences.edit { remove(key) }
    }
}
