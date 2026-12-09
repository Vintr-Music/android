package pw.vintr.music.core.audio.equalizer.domain.model

data class EqualizerModel(
    val bands: List<BandModel>,
    val presets: List<PresetModel>,
    val currentPreset: PresetModel? = null,
    val enabled: Boolean = false,
)