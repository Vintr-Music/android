package pw.vintr.music.core.domain.di

import org.koin.dsl.bind
import org.koin.dsl.module
import pw.vintr.music.core.domain.primaryLoader.PrimaryLoaderInteractor
import pw.vintr.music.core.domain.primaryLoader.PrimaryLoaderInteractorImpl
import pw.vintr.music.core.domain.user.useCase.AuthorizeUseCase
import pw.vintr.music.core.domain.user.useCase.GetAuthorizeStateUseCase
import pw.vintr.music.core.domain.user.useCase.GetProfileUseCase
import pw.vintr.music.core.domain.user.useCase.RegisterUseCase

val coreDomainModule = module {
    interactor { PrimaryLoaderInteractorImpl() } bind PrimaryLoaderInteractor::class

    single { AuthorizeUseCase(get()) }
    single { RegisterUseCase(get()) }
    single { GetAuthorizeStateUseCase(get()) }
    single { GetProfileUseCase(get()) }
}
