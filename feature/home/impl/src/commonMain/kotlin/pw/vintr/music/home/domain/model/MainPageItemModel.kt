package pw.vintr.music.home.domain.model

import pw.vintr.music.core.domain.library.model.album.AlbumModel

internal data class MainPageItemModel(
    val artist: String,
    val albums: List<AlbumModel>,
)
