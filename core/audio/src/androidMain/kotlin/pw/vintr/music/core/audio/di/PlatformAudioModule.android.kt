package pw.vintr.music.core.audio.di

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import pw.vintr.music.core.audio.equalizer.data.controller.AndroidEqualizerController
import pw.vintr.music.core.audio.equalizer.domain.controller.EqualizerController
import pw.vintr.music.core.audio.player.data.controller.AndroidAudioRouteChecker
import pw.vintr.music.core.audio.player.data.controller.Media3MediaPlayerController
import pw.vintr.music.core.audio.player.data.session.AudioSessionPreferencesDataSource
import pw.vintr.music.core.audio.player.data.session.AudioSessionRepository
import pw.vintr.music.core.audio.player.domain.controller.AudioRouteChecker
import pw.vintr.music.core.audio.player.domain.controller.MediaPlayerController
import pw.vintr.music.core.audio.visualizer.data.controller.AndroidVisualizerController
import pw.vintr.music.core.audio.visualizer.domain.controller.VisualizerController

actual val platformAudioModule = module {
    single { AudioSessionPreferencesDataSource(get()) }
    single { AudioSessionRepository(get()) }

    single<MediaPlayerController> { Media3MediaPlayerController(androidContext()) }
    single<AudioRouteChecker> { AndroidAudioRouteChecker(androidContext()) }
    single<EqualizerController> { AndroidEqualizerController(get()) }
    single<VisualizerController> { AndroidVisualizerController(get()) }
}