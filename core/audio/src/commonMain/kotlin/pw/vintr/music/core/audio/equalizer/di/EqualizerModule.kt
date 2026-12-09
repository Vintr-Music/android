package pw.vintr.music.core.audio.equalizer.di

import org.koin.dsl.module
import pw.vintr.music.core.audio.equalizer.data.repository.EqualizerRepositoryImpl
import pw.vintr.music.core.audio.equalizer.data.source.EqualizerCacheDataSource
import pw.vintr.music.core.audio.equalizer.data.source.EqualizerPreferencesDataSource
import pw.vintr.music.core.audio.equalizer.domain.interactor.EqualizerInteractor
import pw.vintr.music.core.audio.equalizer.domain.repository.EqualizerRepository
import pw.vintr.music.core.domain.di.interactor

val equalizerModule = module {
    single { EqualizerCacheDataSource(get(), get()) }
    single { EqualizerPreferencesDataSource(get()) }
    single<EqualizerRepository> { EqualizerRepositoryImpl(get(), get()) }

    interactor {
        EqualizerInteractor(
            equalizerController = get(),
            equalizerRepository = get(),
        )
    }
}