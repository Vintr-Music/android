package pw.vintr.music.core.data.settings.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import pw.vintr.music.core.data.settings.source.SettingsPreferencesDataSource
import pw.vintr.music.core.domain.settings.repository.SettingsRepository

class SettingsRepositoryImpl(
    private val preferencesDataSource: SettingsPreferencesDataSource,
) : SettingsRepository {

    private val needSpeakerNotificationFlow = MutableStateFlow(
        preferencesDataSource.getNeedSpeakerNotification()
    )

    override fun setNeedSpeakerNotification(value: Boolean) {
        preferencesDataSource.setNeedSpeakerNotification(value)
        needSpeakerNotificationFlow.value = value
    }

    override fun getNeedSpeakerNotification() = needSpeakerNotificationFlow.value

    override fun getNeedSpeakerNotificationFlow() = needSpeakerNotificationFlow.asStateFlow()
}
