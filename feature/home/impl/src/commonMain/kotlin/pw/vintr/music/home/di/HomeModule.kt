package pw.vintr.music.home.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module
import pw.vintr.music.home.data.source.MainPageRemoteDataSource
import pw.vintr.music.home.data.repository.MainPageRepositoryImpl
import pw.vintr.music.home.domain.repository.MainPageRepository
import pw.vintr.music.home.domain.usecase.GetMainPageContentUseCase
import pw.vintr.music.home.presentation.viewmodel.HomeViewModel

val homeModule = module {
    single { MainPageRemoteDataSource(get()) }
    single { MainPageRepositoryImpl(get(), get()) } bind MainPageRepository::class
    single { GetMainPageContentUseCase(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get()) }
}
