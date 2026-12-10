package pw.vintr.music.library.presentation.model

import pw.vintr.music.core.domain.library.model.artist.ArtistModel

internal data class LibraryScreenData(
    val personalLibraryItems: List<PersonalLibraryItem> = listOf(
        PersonalLibraryItem.ARTISTS,
        PersonalLibraryItem.ALBUMS,
        PersonalLibraryItem.PLAYLISTS,
    ),
    val artists: List<ArtistModel>,
)
