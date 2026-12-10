package pw.vintr.music.trackactionsheet.presentation.entity

import pw.vintr.music.trackactionsheet.domain.model.TrackAction

data class TrackActionResult(
    val action: TrackAction,
) {
    companion object {
        const val KEY = "track-action-result"
    }
}
