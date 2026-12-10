package pw.vintr.music.home.domain.repository

import pw.vintr.music.home.domain.model.MainPageItemModel

internal interface MainPageRepository {
    suspend fun getMainPageItems(): List<MainPageItemModel>
}
