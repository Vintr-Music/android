package pw.vintr.music.core.ui.kit.button

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import pw.vintr.music.core.ui.theme.RubikMedium16
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme

@Composable
fun ButtonText(
    modifier: Modifier = Modifier,
    text: String,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentColor: Color = VintrMusicExtendedTheme.colors.textButtonContent,
    disabledContentColor: Color = VintrMusicExtendedTheme.colors.textButtonDisabledContent,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isInteractive = enabled && !isLoading
    val resolvedContentColor = if (enabled) contentColor else disabledContentColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .clickable(
                enabled = isInteractive,
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!isLoading) {
            Text(
                text = text,
                style = RubikMedium16,
                color = resolvedContentColor,
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = contentColor,
            )
        }
    }
}
