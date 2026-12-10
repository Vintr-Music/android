package pw.vintr.music.core.data.preferences

import java.io.File
import java.util.Properties
import java.util.concurrent.ConcurrentHashMap

/**
 * File-backed [KeyValuePreferences] for desktop/JVM.
 * Stores values under `~/.vintr-music/preferences.properties`.
 */
class FileKeyValuePreferences(
    private val file: File = File(
        System.getProperty("user.home"),
        ".vintr-music/preferences.properties",
    ),
) : KeyValuePreferences {

    private val lock = Any()
    private val cache = ConcurrentHashMap<String, String>()

    init {
        synchronized(lock) {
            if (file.exists()) {
                file.reader().use { reader ->
                    Properties().apply { load(reader) }.forEach { key, value ->
                        cache[key.toString()] = value.toString()
                    }
                }
            }
        }
    }

    override fun getString(key: String): String? = cache[key]

    override fun putString(key: String, value: String) {
        cache[key] = value
        persist()
    }

    override fun getInt(key: String, defaultValue: Int): Int =
        cache[key]?.toIntOrNull() ?: defaultValue

    override fun putInt(key: String, value: Int) {
        cache[key] = value.toString()
        persist()
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        cache[key]?.toBooleanStrictOrNull() ?: defaultValue

    override fun putBoolean(key: String, value: Boolean) {
        cache[key] = value.toString()
        persist()
    }

    override fun remove(key: String) {
        cache.remove(key)
        persist()
    }

    private fun persist() {
        synchronized(lock) {
            file.parentFile?.mkdirs()
            val properties = Properties()
            cache.forEach { (key, value) -> properties.setProperty(key, value) }
            file.writer().use { writer ->
                properties.store(writer, "Vintr Music preferences")
            }
        }
    }
}
