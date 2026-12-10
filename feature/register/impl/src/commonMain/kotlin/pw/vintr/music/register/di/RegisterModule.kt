package pw.vintr.music.register.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.register.domain.usecase.RegisterUseCase
import pw.vintr.music.register.presentation.viewmodel.RegisterViewModel

val registerModule = module {
    single { RegisterUseCase(get()) }
    viewModel { RegisterViewModel(get(), get()) }
}
