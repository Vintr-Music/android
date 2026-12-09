package pw.vintr.music.core.audio.equalizer.domain.model

data class BandModel(
    val number: Short,
    val centerFrequency: Int,
    val lowerLevel: Int,
    val upperLevel: Int,
    val currentLevel: Int,
)