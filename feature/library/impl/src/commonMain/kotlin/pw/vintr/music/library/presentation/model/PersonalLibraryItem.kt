package pw.vintr.music.library.presentation.model

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import pw.vintr.music.core.ui.resources.ic_album
import pw.vintr.music.core.ui.resources.ic_artist
import pw.vintr.music.core.ui.resources.ic_playlist
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.feature.library.impl.resources.Res
import pw.vintr.music.feature.library.impl.resources.library_albums
import pw.vintr.music.feature.library.impl.resources.library_artists
import pw.vintr.music.feature.library.impl.resources.library_playlists

internal enum class PersonalLibraryItem(
    val iconRes: DrawableResource,
    val titleRes: StringResource,
) {
    ARTISTS(
        iconRes = CoreUiRes.drawable.ic_artist,
        titleRes = Res.string.library_artists,
    ),
    ALBUMS(
        iconRes = CoreUiRes.drawable.ic_album,
        titleRes = Res.string.library_albums,
    ),
    PLAYLISTS(
        iconRes = CoreUiRes.drawable.ic_playlist,
        titleRes = Res.string.library_playlists,
    ),
}
