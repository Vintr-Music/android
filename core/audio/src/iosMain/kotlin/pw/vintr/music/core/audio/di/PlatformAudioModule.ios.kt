package pw.vintr.music.core.audio.di

import org.koin.dsl.module
import pw.vintr.music.core.audio.equalizer.data.controller.IosEqualizerController
import pw.vintr.music.core.audio.equalizer.domain.controller.EqualizerController
import pw.vintr.music.core.audio.player.data.controller.IosAudioRouteChecker
import pw.vintr.music.core.audio.player.data.controller.IosMediaPlayerController
import pw.vintr.music.core.audio.player.data.engine.IosAudioEngineSession
import pw.vintr.music.core.audio.player.domain.controller.AudioRouteChecker
import pw.vintr.music.core.audio.player.domain.controller.MediaPlayerController
import pw.vintr.music.core.audio.visualizer.data.controller.IosVisualizerController
import pw.vintr.music.core.audio.visualizer.domain.controller.VisualizerController

actual val platformAudioModule = module {
    single { IosAudioEngineSession() }
    single<MediaPlayerController> { IosMediaPlayerController() }
    single<AudioRouteChecker> { IosAudioRouteChecker() }
    single<EqualizerController> { IosEqualizerController(get()) }
    single<VisualizerController> { IosVisualizerController(get()) }
}