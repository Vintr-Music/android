package pw.vintr.music.home.domain.model

internal enum class MainPageWelcomeModel {
    MORNING,
    DAY,
    EVENING;

    companion object {
        fun getByHour(hour: Int): MainPageWelcomeModel = when (hour) {
            in 6..11 -> MORNING
            in 12..17 -> DAY
            else -> EVENING
        }
    }
}
