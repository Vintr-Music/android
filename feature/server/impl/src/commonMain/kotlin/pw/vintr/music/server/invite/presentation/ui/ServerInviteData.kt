package pw.vintr.music.server.invite.presentation.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import pw.vintr.music.core.ui.theme.Gilroy12
import pw.vintr.music.core.ui.theme.Gilroy14
import pw.vintr.music.core.ui.theme.Gilroy16
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.feature.server.impl.resources.Res
import pw.vintr.music.feature.server.impl.resources.invite_code
import pw.vintr.music.feature.server.impl.resources.invite_no_expiration
import pw.vintr.music.feature.server.impl.resources.invite_one_time
import pw.vintr.music.feature.server.impl.resources.invite_unlimited
import pw.vintr.music.feature.server.impl.resources.invite_until
import pw.vintr.music.server.common.domain.model.ServerInviteModel
import pw.vintr.music.server.common.domain.model.formatInviteExpiryMillis

@Composable
internal fun ServerInviteData(
    modifier: Modifier = Modifier,
    invite: ServerInviteModel,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(
                if (invite.isUnlimited) {
                    Res.string.invite_unlimited
                } else {
                    Res.string.invite_one_time
                },
            ),
            style = Gilroy16,
            color = VintrMusicExtendedTheme.colors.textRegular,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.invite_code, invite.code),
            style = Gilroy14,
            color = VintrMusicExtendedTheme.colors.textRegular,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = invite.expiry?.let { expiryMillis ->
                stringResource(
                    Res.string.invite_until,
                    formatInviteExpiryMillis(expiryMillis),
                )
            } ?: stringResource(Res.string.invite_no_expiration),
            style = Gilroy12,
            color = VintrMusicExtendedTheme.colors.textSecondary,
        )
    }
}