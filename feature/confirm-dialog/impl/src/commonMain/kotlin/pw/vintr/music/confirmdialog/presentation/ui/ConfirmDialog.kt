package pw.vintr.music.confirmdialog.presentation.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import pw.vintr.music.confirmdialog.presentation.viewmodel.ConfirmViewModel
import pw.vintr.music.core.navigation.dialog.ConfirmDialogData
import pw.vintr.music.core.ui.kit.button.ButtonText
import pw.vintr.music.core.ui.theme.Gilroy20
import pw.vintr.music.core.ui.theme.RubikRegular14
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.feature.confirm.dialog.impl.resources.Res
import pw.vintr.music.feature.confirm.dialog.impl.resources.common_cancel
import pw.vintr.music.feature.confirm.dialog.impl.resources.common_ok

@Composable
internal fun ConfirmDialog(
    data: ConfirmDialogData,
    viewModel: ConfirmViewModel = koinViewModel(),
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
    ) {
        Text(
            text = data.title,
            color = VintrMusicExtendedTheme.colors.textRegular,
            style = Gilroy20,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = data.message,
            color = VintrMusicExtendedTheme.colors.textSecondary,
            style = RubikRegular14,
        )
        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            ButtonText(
                modifier = Modifier.weight(1f),
                text = data.declineText ?: stringResource(Res.string.common_cancel),
                onClick = { viewModel.decline() },
            )
            Spacer(modifier = Modifier.width(12.dp))
            ButtonText(
                modifier = Modifier.weight(1f),
                text = data.acceptText ?: stringResource(Res.string.common_ok),
                onClick = { viewModel.accept() },
            )
        }
    }
}
