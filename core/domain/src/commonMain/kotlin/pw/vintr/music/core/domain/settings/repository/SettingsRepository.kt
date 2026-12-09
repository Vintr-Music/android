package pw.vintr.music.core.domain.settings.repository

import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {

    fun setNeedSpeakerNotification(value: Boolean)

    fun getNeedSpeakerNotification(): Boolean

    fun getNeedSpeakerNotificationFlow(): StateFlow<Boolean>
}
