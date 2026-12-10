package pw.vintr.music.albumactionsheet.presentation.entity

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import pw.vintr.music.albumactionsheet.domain.model.AlbumAction
import pw.vintr.music.core.ui.resources.Res as CoreUiRes
import pw.vintr.music.core.ui.resources.ic_add_to_queue
import pw.vintr.music.core.ui.resources.ic_play_next
import pw.vintr.music.feature.action.sheet.album.impl.resources.Res
import pw.vintr.music.feature.action.sheet.album.impl.resources.add_to_queue
import pw.vintr.music.feature.action.sheet.album.impl.resources.play_next

internal val AlbumAction.iconRes: DrawableResource
    get() = when (this) {
        AlbumAction.PLAY_NEXT -> CoreUiRes.drawable.ic_play_next
        AlbumAction.ADD_TO_QUEUE -> CoreUiRes.drawable.ic_add_to_queue
    }

internal val AlbumAction.titleRes: StringResource
    get() = when (this) {
        AlbumAction.PLAY_NEXT -> Res.string.play_next
        AlbumAction.ADD_TO_QUEUE -> Res.string.add_to_queue
    }
