package pw.vintr.music.core.domain.library.model.search

import pw.vintr.music.core.domain.library.model.album.AlbumModel
import pw.vintr.music.core.domain.library.model.artist.ArtistModel
import pw.vintr.music.core.domain.library.model.track.TrackModel

data class SearchContent(
    val artists: List<ArtistModel>,
    val albums: List<AlbumModel>,
    val tracks: List<TrackModel>,
)