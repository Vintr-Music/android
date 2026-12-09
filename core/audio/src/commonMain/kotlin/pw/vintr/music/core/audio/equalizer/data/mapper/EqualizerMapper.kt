package pw.vintr.music.core.audio.equalizer.data.mapper

import pw.vintr.music.core.audio.equalizer.domain.model.BandModel
import pw.vintr.music.core.audio.equalizer.domain.model.EqualizerModel
import pw.vintr.music.core.audio.equalizer.domain.model.PresetModel
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.BandCacheObject
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.EqualizerCacheObject
import pw.vintr.music.core.database.cacheDomain.equalizer.entity.PresetCacheObject

fun EqualizerModel.toCacheObject() = EqualizerCacheObject(
    bands = bands.map { it.toCacheObject() },
    presets = presets.map { it.toCacheObject() },
    currentPreset = currentPreset?.toCacheObject(),
    enabled = enabled,
)

fun EqualizerCacheObject.toModel() = EqualizerModel(
    bands = bands.map { it.toModel() },
    presets = presets.map { it.toModel() },
    currentPreset = currentPreset?.toModel(),
    enabled = enabled,
)

fun BandModel.toCacheObject() = BandCacheObject(
    number = number,
    centerFrequency = centerFrequency,
    lowerLevel = lowerLevel,
    upperLevel = upperLevel,
    currentLevel = currentLevel,
)

fun BandCacheObject.toModel() = BandModel(
    number,
    centerFrequency,
    lowerLevel,
    upperLevel,
    currentLevel,
)

fun PresetModel.toCacheObject() = PresetCacheObject(number = number, name = name)

fun PresetCacheObject.toModel() = PresetModel(number, name)