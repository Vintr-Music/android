package pw.vintr.music.home.presentation.model

import androidx.compose.runtime.Stable
import pw.vintr.music.core.domain.library.model.album.AlbumModel

@Stable
internal data class MainPageItemPresentationModel(
    val artist: String,
    val albums: List<AlbumModel>,
)
