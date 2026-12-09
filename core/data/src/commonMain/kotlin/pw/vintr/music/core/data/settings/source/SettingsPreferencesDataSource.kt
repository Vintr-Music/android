package pw.vintr.music.core.data.settings.source

import pw.vintr.music.core.data.preferences.KeyValuePreferences

class SettingsPreferencesDataSource(
    private val preferences: KeyValuePreferences,
) {
    companion object {
        private const val KEY_SPEAKER_NOTIFICATION = "need-speaker-notification"
    }

    fun setNeedSpeakerNotification(value: Boolean) {
        preferences.putBoolean(KEY_SPEAKER_NOTIFICATION, value)
    }

    fun getNeedSpeakerNotification() =
        preferences.getBoolean(KEY_SPEAKER_NOTIFICATION, defaultValue = false)
}
