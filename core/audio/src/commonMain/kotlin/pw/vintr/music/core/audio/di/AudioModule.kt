package pw.vintr.music.core.audio.di

import org.koin.dsl.module
import pw.vintr.music.core.audio.equalizer.di.equalizerModule
import pw.vintr.music.core.audio.player.di.playerModule
import pw.vintr.music.core.audio.visualizer.di.visualizerModule

val coreAudioModule = module {
    includes(playerModule, equalizerModule, visualizerModule)
}
