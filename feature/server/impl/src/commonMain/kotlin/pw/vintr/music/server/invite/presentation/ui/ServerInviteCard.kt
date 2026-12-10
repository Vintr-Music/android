package pw.vintr.music.server.invite.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.core.ui.kit.modifier.cardContainer
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.feature.server.impl.resources.Res
import pw.vintr.music.feature.server.impl.resources.ic_invite_personal
import pw.vintr.music.feature.server.impl.resources.ic_invite_unlimited
import pw.vintr.music.server.common.domain.model.ServerInviteModel

@Composable
internal fun ServerInviteCard(
    modifier: Modifier = Modifier,
    invite: ServerInviteModel,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardContainer(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(
                if (invite.isUnlimited) {
                    Res.drawable.ic_invite_unlimited
                } else {
                    Res.drawable.ic_invite_personal
                },
            ),
            tint = VintrMusicExtendedTheme.colors.textRegular,
            contentDescription = null,
        )
        ServerInviteData(
            modifier = Modifier.weight(1f),
            invite = invite,
        )
    }
}