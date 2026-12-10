package pw.vintr.music.nowplaying.player.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import pw.vintr.music.nowplaying.player.presentation.viewmodel.NowPlayingViewModel

internal val playerModule = module {
    viewModel { NowPlayingViewModel(get()) }
}