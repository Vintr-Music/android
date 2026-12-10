package pw.vintr.music.home.domain.usecase

import pw.vintr.music.home.domain.model.MainPageItemModel
import pw.vintr.music.home.domain.repository.MainPageRepository

internal class GetMainPageContentUseCase(
    private val mainPageRepository: MainPageRepository,
) {
    suspend operator fun invoke(): List<MainPageItemModel> =
        mainPageRepository.getMainPageItems()
}
