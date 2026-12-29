package pw.vintr.music.core.ui.kit.haze

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurDefaults
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

private val VintrHazeBlurRadius = HazeBlurDefaults.blurRadius * 0.5f

@Composable
fun Modifier.hazeBlurBackground(hazeState: HazeState): Modifier {
    val background = MaterialTheme.colorScheme.background
    val style = remember(background) {
        HazeBlurStyle {
            blurRadius(VintrHazeBlurRadius)
            backgroundColor(background)
        }
    }

    return hazeBlur(
        input = HazeInput.Sources(hazeState),
        style = style,
    )
}
