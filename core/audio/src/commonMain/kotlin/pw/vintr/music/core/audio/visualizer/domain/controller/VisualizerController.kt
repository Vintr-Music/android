package pw.vintr.music.core.audio.visualizer.domain.controller

import kotlinx.coroutines.flow.Flow

interface VisualizerController {

    val waveformData: Flow<List<Byte>>

    fun setPermissionGranted(permissionGranted: Boolean)
}