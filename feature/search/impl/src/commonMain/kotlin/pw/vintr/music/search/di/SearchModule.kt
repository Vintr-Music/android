package pw.vintr.music.search.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module
import pw.vintr.music.core.domain.di.interactor
import pw.vintr.music.search.data.source.SearchHistoryCacheDataSource
import pw.vintr.music.search.data.repository.SearchHistoryRepositoryImpl
import pw.vintr.music.search.domain.interactor.SearchHistoryInteractor
import pw.vintr.music.search.domain.repository.SearchHistoryRepository
import pw.vintr.music.search.presentation.viewmodel.SearchViewModel

val searchModule = module {
    single { SearchHistoryCacheDataSource(get()) }
    single { SearchHistoryRepositoryImpl(get()) } bind SearchHistoryRepository::class
    interactor { SearchHistoryInteractor(get()) }
    viewModel { SearchViewModel(get(), get(), get()) }
}
