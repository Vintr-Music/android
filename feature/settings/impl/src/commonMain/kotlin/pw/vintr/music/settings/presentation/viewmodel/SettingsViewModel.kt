package pw.vintr.music.settings.presentation.viewmodel

import kotlinx.coroutines.flow.map
import pw.vintr.music.core.domain.settings.PlaybackSettingsInteractor
import pw.vintr.music.core.presentation.base.BaseViewModel
import pw.vintr.music.equalizer.presentation.navigation.EqualizerNavigationScreen

internal class SettingsViewModel(
    private val playbackSettingsInteractor: PlaybackSettingsInteractor,
) : BaseViewModel() {

    val screenState = playbackSettingsInteractor
        .getNeedSpeakerNotificationFlow()
        .map { SettingsState(needSpeakerNotification = it) }
        .stateInThis(
            initialValue = SettingsState(
                needSpeakerNotification = playbackSettingsInteractor
                    .getNeedSpeakerNotification()
            )
        )

    fun openEqualizer() {
        navigator.forward(EqualizerNavigationScreen)
    }

    fun setNeedSpeakerNotification(value: Boolean) {
        playbackSettingsInteractor.setNeedSpeakerNotification(value)
    }
}

internal data class SettingsState(
    val needSpeakerNotification: Boolean = false,
)
