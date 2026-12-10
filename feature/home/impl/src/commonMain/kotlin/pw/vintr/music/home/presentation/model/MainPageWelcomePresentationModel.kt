package pw.vintr.music.home.presentation.model

import org.jetbrains.compose.resources.StringResource
import pw.vintr.music.feature.home.impl.resources.Res
import pw.vintr.music.feature.home.impl.resources.welcome_title_day
import pw.vintr.music.feature.home.impl.resources.welcome_title_evening
import pw.vintr.music.feature.home.impl.resources.welcome_title_morning

internal enum class MainPageWelcomePresentationModel(
    val titleRes: StringResource,
) {
    MORNING(titleRes = Res.string.welcome_title_morning),
    DAY(titleRes = Res.string.welcome_title_day),
    EVENING(titleRes = Res.string.welcome_title_evening),
}
