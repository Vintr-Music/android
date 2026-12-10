package pw.vintr.music.server.common.presentation.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import pw.vintr.music.core.ui.theme.Gilroy14
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.feature.server.impl.resources.Res
import pw.vintr.music.feature.server.impl.resources.ic_server_cloud
import pw.vintr.music.server.common.domain.model.ServerModel

@Composable
fun ServerItem(
    modifier: Modifier = Modifier,
    server: ServerModel,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(Res.drawable.ic_server_cloud),
            contentDescription = null,
        )
        Text(
            modifier = Modifier.weight(1f),
            text = server.name,
            style = Gilroy14,
            color = VintrMusicExtendedTheme.colors.textRegular,
        )
    }
}