package pw.vintr.music.core.domain.alert.model

import org.jetbrains.compose.resources.StringResource
import pw.vintr.music.core.domain.resources.Res
import pw.vintr.music.core.domain.resources.error_alert_login_message
import pw.vintr.music.core.domain.resources.error_alert_server_message
import pw.vintr.music.core.domain.resources.error_alert_title

open class AlertModel(
    open val titleRes: StringResource,
    open val messageRes: StringResource,
)

class CommonError(
    titleRes: StringResource = Res.string.error_alert_title,
    messageRes: StringResource = Res.string.error_alert_server_message,
) : AlertModel(
    titleRes = titleRes,
    messageRes = messageRes,
)

/** Temporary in :core:domain; will move to auth/login feature later. */
class LoginError(
    titleRes: StringResource = Res.string.error_alert_title,
    messageRes: StringResource = Res.string.error_alert_login_message,
) : AlertModel(
    titleRes = titleRes,
    messageRes = messageRes,
)
