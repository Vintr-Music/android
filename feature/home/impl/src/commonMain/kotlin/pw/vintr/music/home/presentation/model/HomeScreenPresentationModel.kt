package pw.vintr.music.home.presentation.model

import androidx.compose.runtime.Stable

@Stable
internal data class HomeScreenPresentationModel(
    val welcome: MainPageWelcomePresentationModel,
    val items: List<MainPageItemPresentationModel>,
)
