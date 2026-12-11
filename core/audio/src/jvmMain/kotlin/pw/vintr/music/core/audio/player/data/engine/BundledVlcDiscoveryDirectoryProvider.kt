package pw.vintr.music.core.audio.player.data.engine

import uk.co.caprica.vlcj.factory.discovery.provider.DiscoveryDirectoryProvider
import java.io.File

/**
 * Prefers LibVLC shipped with the desktop app via Compose
 * [compose.application.resources.dir] (packaged) or the same property
 * set for Gradle/IDE [run] against prepared [desktopLibs].
 *
 * Registered through ServiceLoader — see
 * `META-INF/services/uk.co.caprica.vlcj.factory.discovery.provider.DiscoveryDirectoryProvider`.
 */
class BundledVlcDiscoveryDirectoryProvider : DiscoveryDirectoryProvider {

    override fun priority(): Int = Int.MAX_VALUE

    override fun supported(): Boolean = true

    override fun directories(): Array<String> {
        val resolved = resolveBundledVlcDirectory() ?: return emptyArray()
        return arrayOf(resolved.absolutePath)
    }

    companion object {
        private val nativeMarkers = listOf("libvlc.dll", "libvlc.dylib", "libvlc.so", "libvlccore.dll")

        private val platformSubdirs = listOf(
            "windows-x64",
            "windows-arm64",
            "macos-arm64",
            "macos-x64",
            "linux-x64",
            "linux-arm64",
            "windows",
            "macos",
            "linux",
        )

        fun resolveBundledVlcDirectory(): File? {
            val fromProperty = System.getProperty("compose.application.resources.dir")
                ?.takeIf { it.isNotBlank() }
                ?.let(::File)
                ?.let(::resolveVlcRoot)
            if (fromProperty != null) return fromProperty

            val userDir = File(System.getProperty("user.dir") ?: return null)
            val fallbacks = listOf(
                File(userDir, "desktopLibs"),
                File(userDir, "desktop-app/desktopLibs"),
            )
            return fallbacks.firstNotNullOfOrNull(::resolveVlcRoot)
        }

        fun configureJnaLibraryPath() {
            val dir = resolveBundledVlcDirectory() ?: return
            val absolute = dir.absolutePath
            val existing = System.getProperty("jna.library.path")
            if (existing.isNullOrBlank()) {
                System.setProperty("jna.library.path", absolute)
            } else if (!existing.split(File.pathSeparator).contains(absolute)) {
                System.setProperty("jna.library.path", absolute + File.pathSeparator + existing)
            }
        }

        private fun resolveVlcRoot(candidate: File): File? {
            if (!candidate.isDirectory) return null
            if (containsLibVlc(candidate)) return candidate
            return platformSubdirs
                .map { File(candidate, it) }
                .firstOrNull(::containsLibVlc)
        }

        private fun containsLibVlc(dir: File): Boolean =
            nativeMarkers.any { File(dir, it).isFile }
    }
}
