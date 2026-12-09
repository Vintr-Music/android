package pw.vintr.music.core.audio.visualizer.di

import org.koin.dsl.module
import pw.vintr.music.core.audio.visualizer.domain.interactor.VisualizerInteractor
import pw.vintr.music.core.domain.di.interactor

val visualizerModule = module {
    interactor {
        VisualizerInteractor(
            visualizerController = get(),
            playerInteractor = get(),
        )
    }
}