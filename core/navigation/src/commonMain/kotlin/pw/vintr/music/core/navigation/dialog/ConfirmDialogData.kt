package pw.vintr.music.core.navigation.dialog

import kotlinx.serialization.Serializable

@Serializable
data class ConfirmDialogData(
    val title: String,
    val message: String,
    val acceptText: String? = null,
    val declineText: String? = null,
)
