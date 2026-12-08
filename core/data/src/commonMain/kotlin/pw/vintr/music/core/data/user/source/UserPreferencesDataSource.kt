package pw.vintr.music.core.data.user.source

import pw.vintr.music.core.data.preferences.KeyValuePreferences

class UserPreferencesDataSource(
    private val preferences: KeyValuePreferences,
) {
    companion object {
        private const val KEY_USER_ACCESS_TOKEN = "access-token"
        private const val KEY_USER_ID = "user-id"
    }

    fun setAccessToken(accessToken: String) {
        preferences.putString(KEY_USER_ACCESS_TOKEN, accessToken)
    }

    fun getAccessToken() = preferences.getString(KEY_USER_ACCESS_TOKEN)

    fun removeAccessToken() = preferences.remove(KEY_USER_ACCESS_TOKEN)

    fun setUserId(userId: String) {
        preferences.putString(KEY_USER_ID, userId)
    }

    fun getUserId() = preferences.getString(KEY_USER_ID)

    fun removeUserId() = preferences.remove(KEY_USER_ID)
}
