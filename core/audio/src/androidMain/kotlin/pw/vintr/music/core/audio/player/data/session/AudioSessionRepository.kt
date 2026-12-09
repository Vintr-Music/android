package pw.vintr.music.core.audio.player.data.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AudioSessionRepository(
    private val preferencesDataSource: AudioSessionPreferencesDataSource,
) {

    private val sessionIdFlow = MutableStateFlow(preferencesDataSource.getSessionId())

    fun setSessionId(sessionId: Int) {
        preferencesDataSource.setSessionId(sessionId)
        sessionIdFlow.value = sessionId
    }

    fun getSessionId(): Int = sessionIdFlow.value

    fun getSessionIdFlow() = sessionIdFlow.asStateFlow()
}