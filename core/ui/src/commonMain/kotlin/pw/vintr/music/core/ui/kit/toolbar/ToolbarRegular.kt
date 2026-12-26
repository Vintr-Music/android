package pw.vintr.music.core.ui.kit.toolbar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import pw.vintr.music.core.ui.kit.dimen.LocalContentInsets
import pw.vintr.music.core.ui.resources.Res
import pw.vintr.music.core.ui.resources.ic_back
import pw.vintr.music.core.ui.theme.Bee1
import pw.vintr.music.core.ui.theme.Gilroy18
import pw.vintr.music.core.ui.theme.VintrMusicExtendedTheme
import pw.vintr.music.core.ui.tools.extension.Empty

@Composable
fun ToolbarRegular(
    modifier: Modifier = Modifier,
    title: String = String.Empty,
    titleOpacity: Float = 1f,
    showBackButton: Boolean = true,
    onBackPressed: () -> Unit = {},
    paddingValues: PaddingValues? = null,
    backButtonColor: Color = Bee1,
    center: @Composable (BoxScope.() -> Unit)? = null,
    trailing: @Composable BoxScope.() -> Unit = { },
) {
    val contentInsets = LocalContentInsets.current
    val toolbarDimens = LocalToolbarDimens.current
    val resolvedPadding = paddingValues
        ?: PaddingValues(horizontal = toolbarDimens.horizontalPadding)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = toolbarDimens.topPadding)
            .height(toolbarDimens.height)
            .padding(resolvedPadding)
            .padding(
                start = contentInsets.start,
                end = contentInsets.end,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBackButton) {
            ToolbarIconButton(
                icon = Res.drawable.ic_back,
                onClick = onBackPressed,
                tint = backButtonColor,
                contentDescription = "Back button icon",
            )
        } else {
            Box(modifier = Modifier.size(toolbarDimens.buttonSize))
        }
        if (center != null) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                center()
            }
        } else {
            Text(
                modifier = Modifier
                    .weight(1f)
                    .alpha(titleOpacity),
                text = title,
                textAlign = TextAlign.Center,
                maxLines = 1,
                style = Gilroy18,
                color = VintrMusicExtendedTheme.colors.textRegular,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier.size(toolbarDimens.buttonSize),
            contentAlignment = Alignment.Center,
        ) {
            trailing()
        }
    }
}
