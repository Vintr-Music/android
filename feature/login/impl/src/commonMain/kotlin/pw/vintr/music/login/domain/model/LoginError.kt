package pw.vintr.music.login.domain.model

import org.jetbrains.compose.resources.StringResource
import pw.vintr.music.core.domain.alert.model.AlertModel
import pw.vintr.music.feature.login.impl.resources.Res
import pw.vintr.music.feature.login.impl.resources.error_alert_login_message
import pw.vintr.music.feature.login.impl.resources.error_alert_title

internal class LoginError(
    titleRes: StringResource = Res.string.error_alert_title,
    messageRes: StringResource = Res.string.error_alert_login_message,
) : AlertModel(
    titleRes = titleRes,
    messageRes = messageRes,
)
