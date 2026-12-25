package pw.vintr.music.desktop

internal object WindowsDesktopRendering {
    fun configureFromOperatingSystem() {
        if (!System.getProperty("os.name").orEmpty().contains("windows", ignoreCase = true)) {
            return
        }

        val explicitApi = System.getenv("SKIKO_RENDER_API")
            ?: System.getProperty("skiko.renderApi")
        if (explicitApi.isNullOrBlank()) {
            System.setProperty("skiko.renderApi", "SOFTWARE")
        }
    }
}
