package pw.vintr.music.home.data.repository

import pw.vintr.music.core.data.library.media.MediaServerBaseUrlProvider
import pw.vintr.music.home.data.source.MainPageRemoteDataSource
import pw.vintr.music.home.data.mapper.toModel
import pw.vintr.music.home.domain.model.MainPageItemModel
import pw.vintr.music.home.domain.repository.MainPageRepository

internal class MainPageRepositoryImpl(
    private val mainPageRemoteDataSource: MainPageRemoteDataSource,
    private val baseUrlProvider: MediaServerBaseUrlProvider,
) : MainPageRepository {

    override suspend fun getMainPageItems(): List<MainPageItemModel> =
        mainPageRemoteDataSource.getMainPageContent().map { it.toModel(baseUrlProvider.get()) }
}
