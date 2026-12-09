package pw.vintr.music.home.presentation.mapper

import pw.vintr.music.home.domain.model.MainPageItemModel
import pw.vintr.music.home.domain.model.MainPageWelcomeModel
import pw.vintr.music.home.presentation.model.MainPageItemPresentationModel
import pw.vintr.music.home.presentation.model.MainPageWelcomePresentationModel

fun MainPageWelcomeModel.toPresentationModel(): MainPageWelcomePresentationModel = when (this) {
    MainPageWelcomeModel.MORNING -> MainPageWelcomePresentationModel.MORNING
    MainPageWelcomeModel.DAY -> MainPageWelcomePresentationModel.DAY
    MainPageWelcomeModel.EVENING -> MainPageWelcomePresentationModel.EVENING
}

fun MainPageItemModel.toPresentationModel() = MainPageItemPresentationModel(
    artist = artist,
    albums = albums,
)
