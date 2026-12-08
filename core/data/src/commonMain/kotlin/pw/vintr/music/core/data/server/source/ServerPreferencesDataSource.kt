package pw.vintr.music.core.data.server.source

import pw.vintr.music.core.data.preferences.KeyValuePreferences

class ServerPreferencesDataSource(
    private val preferences: KeyValuePreferences,
) {
    companion object {
        private const val KEY_SERVER_ID = "server-id"
    }

    fun setSelectedServerId(serverId: String) {
        preferences.putString(KEY_SERVER_ID, serverId)
    }

    fun getSelectedServerId() = preferences.getString(KEY_SERVER_ID)

    fun removeSelectedServerId() = preferences.remove(KEY_SERVER_ID)
}
