package pw.vintr.music.trackactionsheet.presentation.entity

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.ic_add_to_playlist
import pw.vintr.music.core.ui.resources.ic_add_to_queue
import pw.vintr.music.core.ui.resources.ic_album
import pw.vintr.music.core.ui.resources.ic_artist
import pw.vintr.music.core.ui.resources.ic_delete
import pw.vintr.music.core.ui.resources.ic_play_next
import pw.vintr.music.feature.action.sheet.track.impl.resources.Res
import pw.vintr.music.feature.action.sheet.track.impl.resources.add_to_queue
import pw.vintr.music.feature.action.sheet.track.impl.resources.open_album
import pw.vintr.music.feature.action.sheet.track.impl.resources.open_artist
import pw.vintr.music.feature.action.sheet.track.impl.resources.play_next
import pw.vintr.music.feature.action.sheet.track.impl.resources.playlist_add
import pw.vintr.music.feature.action.sheet.track.impl.resources.playlist_delete_track
import pw.vintr.music.trackactionsheet.domain.model.TrackAction

internal val TrackAction.iconRes: DrawableResource
    get() = when (this) {
        TrackAction.GO_TO_ALBUM -> CoreUiRes.drawable.ic_album
        TrackAction.GO_TO_ARTIST -> CoreUiRes.drawable.ic_artist
        TrackAction.PLAY_NEXT -> CoreUiRes.drawable.ic_play_next
        TrackAction.ADD_TO_QUEUE -> CoreUiRes.drawable.ic_add_to_queue
        TrackAction.ADD_TO_PLAYLIST -> CoreUiRes.drawable.ic_add_to_playlist
        TrackAction.DELETE_FROM_PLAYLIST -> CoreUiRes.drawable.ic_delete
    }

internal val TrackAction.titleRes: StringResource
    get() = when (this) {
        TrackAction.GO_TO_ALBUM -> Res.string.open_album
        TrackAction.GO_TO_ARTIST -> Res.string.open_artist
        TrackAction.PLAY_NEXT -> Res.string.play_next
        TrackAction.ADD_TO_QUEUE -> Res.string.add_to_queue
        TrackAction.ADD_TO_PLAYLIST -> Res.string.playlist_add
        TrackAction.DELETE_FROM_PLAYLIST -> Res.string.playlist_delete_track
    }
