package pw.vintr.music.core.audio.player.data.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AudioSessionRepository(
    private val preferencesDataSource: AudioSessionPreferencesDataSource,
) {

    private val sessionIdFlow = MutableStateFlow(sanitize(preferencesDataSource.getSessionId()))

    fun setSessionId(sessionId: Int) {
        val sanitized = sanitize(sessionId)
        if (sanitized == sessionIdFlow.value) return
        preferencesDataSource.setSessionId(sanitized)
        sessionIdFlow.value = sanitized
    }

    fun getSessionId(): Int = sessionIdFlow.value

    fun getSessionIdFlow() = sessionIdFlow.asStateFlow()

    private fun sanitize(sessionId: Int): Int =
        // 0 is Media3 AUDIO_SESSION_ID_UNSET / global output mix — never use it.
        if (sessionId <= 0) -1 else sessionId
}
