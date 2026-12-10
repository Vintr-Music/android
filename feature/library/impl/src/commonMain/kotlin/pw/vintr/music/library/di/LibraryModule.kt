package pw.vintr.music.library.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.library.presentation.viewmodel.LibraryViewModel

val libraryModule = module {
    viewModel { LibraryViewModel(get()) }
}
