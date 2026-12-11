package pw.vintr.music.core.audio.di

import org.koin.dsl.module
import pw.vintr.music.core.audio.equalizer.data.controller.VlcjEqualizerController
import pw.vintr.music.core.audio.equalizer.domain.controller.EqualizerController
import pw.vintr.music.core.audio.player.data.controller.JvmAudioRouteChecker
import pw.vintr.music.core.audio.player.data.controller.VlcjMediaPlayerController
import pw.vintr.music.core.audio.player.data.engine.AuthenticatedMediaProxy
import pw.vintr.music.core.audio.player.data.engine.VlcjPlaybackAuthOptions
import pw.vintr.music.core.audio.player.data.engine.VlcjPlaybackCore
import pw.vintr.music.core.audio.player.domain.controller.AudioRouteChecker
import pw.vintr.music.core.audio.player.domain.controller.MediaPlayerController
import pw.vintr.music.core.audio.visualizer.data.controller.VlcjVisualizerController
import pw.vintr.music.core.audio.visualizer.domain.controller.VisualizerController

actual val platformAudioModule = module {
    single { VlcjPlaybackCore() }
    single { VlcjPlaybackAuthOptions(get(), get()) }
    single { AuthenticatedMediaProxy(get()) }
    single<MediaPlayerController> { VlcjMediaPlayerController(get(), get(), get()) }
    single<AudioRouteChecker> { JvmAudioRouteChecker() }
    single<EqualizerController> { VlcjEqualizerController(get()) }
    single<VisualizerController> { VlcjVisualizerController() }
}
