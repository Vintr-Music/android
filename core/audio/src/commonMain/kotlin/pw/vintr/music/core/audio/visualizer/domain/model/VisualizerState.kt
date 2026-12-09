package pw.vintr.music.core.audio.visualizer.domain.model

data class VisualizerState(
    val bytes: List<Byte> = listOf(),
    val enabled: Boolean = false,
)