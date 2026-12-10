package pw.vintr.music.equalizer.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.equalizer.presentation.viewmodel.EqualizerViewModel

val equalizerModule = module {
    viewModel { EqualizerViewModel(get()) }
}
