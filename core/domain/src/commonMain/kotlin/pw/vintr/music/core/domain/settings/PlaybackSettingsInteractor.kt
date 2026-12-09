package pw.vintr.music.core.domain.settings

import pw.vintr.music.core.domain.base.BaseInteractor
import pw.vintr.music.core.domain.settings.repository.SettingsRepository

class PlaybackSettingsInteractor(
    private val repository: SettingsRepository,
) : BaseInteractor() {

    fun setNeedSpeakerNotification(value: Boolean) {
        repository.setNeedSpeakerNotification(value)
    }

    fun getNeedSpeakerNotification() = repository.getNeedSpeakerNotification()

    fun getNeedSpeakerNotificationFlow() = repository.getNeedSpeakerNotificationFlow()
}
