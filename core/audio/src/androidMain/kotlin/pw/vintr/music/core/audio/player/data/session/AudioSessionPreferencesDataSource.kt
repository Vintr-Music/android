package pw.vintr.music.core.audio.player.data.session

import pw.vintr.music.core.data.preferences.KeyValuePreferences

class AudioSessionPreferencesDataSource(
    private val preferences: KeyValuePreferences,
) {
    companion object {
        private const val KEY_SESSION_ID = "audio-session-id"
    }

    fun setSessionId(sessionId: Int) {
        preferences.putInt(KEY_SESSION_ID, sessionId)
    }

    fun getSessionId(): Int = preferences.getInt(KEY_SESSION_ID, defaultValue = -1)
}