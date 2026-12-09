package pw.vintr.music.home.domain.repository

import pw.vintr.music.home.domain.model.MainPageItemModel

interface MainPageRepository {
    suspend fun getMainPageItems(): List<MainPageItemModel>
}
