package pw.vintr.music.core.audio.di

import org.koin.dsl.module

val coreAudioAndroidModule = module {
    includes(platformAudioModule)
}