package pw.vintr.music.core.audio.player.data.source

import pw.vintr.music.core.data.preferences.KeyValuePreferences

class PlayerConfigPreferencesDataSource(
    private val preferences: KeyValuePreferences,
) {
    companion object {
        private const val KEY_REPEAT_MODE = "player-repeat-mode"
        private const val KEY_SHUFFLE_MODE = "player-shuffle-mode"
    }

    fun setRepeatMode(repeatMode: Int) {
        preferences.putInt(KEY_REPEAT_MODE, repeatMode)
    }

    fun getRepeatMode(): Int = preferences.getInt(KEY_REPEAT_MODE, defaultValue = 0)

    fun setShuffleMode(shuffleMode: Int) {
        preferences.putInt(KEY_SHUFFLE_MODE, shuffleMode)
    }

    fun getShuffleMode(): Int = preferences.getInt(KEY_SHUFFLE_MODE, defaultValue = 0)
}