package pw.vintr.music.core.audio.player.domain.controller

interface AudioRouteChecker {
    fun hasExternalAudioOutput(): Boolean
}