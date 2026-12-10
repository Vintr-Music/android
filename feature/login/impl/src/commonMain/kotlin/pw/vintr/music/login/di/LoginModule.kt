package pw.vintr.music.login.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.login.domain.usecase.AuthorizeUseCase
import pw.vintr.music.login.presentation.viewmodel.LoginViewModel

val loginModule = module {
    single { AuthorizeUseCase(get()) }
    viewModel { LoginViewModel(get(), get()) }
}
