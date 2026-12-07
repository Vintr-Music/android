package pw.vintr.music.core.data.preferences

interface KeyValuePreferences {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}
