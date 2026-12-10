package pw.vintr.music.core.navigation.dialog

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface ConfirmDialogData {

    @Serializable
    @SerialName("resource")
    data class Resource(
        val titleRes: Int,
        val messageRes: Int,
        val acceptTextRes: Int? = null,
        val declineTextRes: Int? = null,
    ) : ConfirmDialogData

    @Serializable
    @SerialName("text")
    data class Text(
        val title: String,
        val message: String,
        val acceptText: String? = null,
        val declineText: String? = null,
    ) : ConfirmDialogData
}
