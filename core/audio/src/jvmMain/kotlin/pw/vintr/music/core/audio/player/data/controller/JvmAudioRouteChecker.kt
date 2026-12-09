package pw.vintr.music.core.audio.player.data.controller

import pw.vintr.music.core.audio.player.domain.controller.AudioRouteChecker

class JvmAudioRouteChecker : AudioRouteChecker {
    override fun hasExternalAudioOutput(): Boolean = true
}