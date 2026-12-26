import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.net.URI
import java.util.zip.ZipInputStream

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

compose.resources {
    packageOfResClass = "pw.vintr.music.desktop.resources"
}

kotlin {
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.components.resources)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(project(":feature:app"))
            implementation(project(":core:audio"))
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.jna.jpms)
        }
    }
}

val vlcVersion = "3.0.21"
val desktopLibsDir = layout.projectDirectory.dir("desktopLibs")

data class VlcNativeArtifact(
    val folderName: String,
    val markerFile: String,
    val downloadUrl: String,
)

fun hostVlcArtifact(): VlcNativeArtifact {
    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()
    val isArm = arch.contains("aarch64") || arch == "arm64"

    return when {
        os.contains("win") -> VlcNativeArtifact(
            folderName = if (isArm) "windows-arm64" else "windows-x64",
            markerFile = "libvlc.dll",
            downloadUrl = "https://download.videolan.org/pub/videolan/vlc/$vlcVersion/win64/vlc-$vlcVersion-win64.zip",
        )
        os.contains("mac") -> VlcNativeArtifact(
            folderName = if (isArm) "macos-arm64" else "macos-x64",
            markerFile = "libvlc.dylib",
            downloadUrl = "https://download.videolan.org/pub/videolan/vlc/$vlcVersion/macosx/vlc-$vlcVersion-universal.dmg",
        )
        else -> VlcNativeArtifact(
            folderName = if (isArm) "linux-arm64" else "linux-x64",
            markerFile = "libvlc.so",
            downloadUrl = "",
        )
    }
}

fun containsLibVlc(dir: File, markerFile: String): Boolean =
    File(dir, markerFile).isFile

fun runProcess(vararg command: String, ignoreExitValue: Boolean = false) {
    val process = ProcessBuilder(*command)
        .redirectErrorStream(true)
        .start()
    val output = process.inputStream.bufferedReader().readText()
    val code = process.waitFor()
    if (!ignoreExitValue && code != 0) {
        throw GradleException("Command failed ($code): ${command.joinToString(" ")}\n$output")
    }
}

fun downloadAndExtractWindowsVlc(artifact: VlcNativeArtifact, targetDir: File, cacheDir: File) {
    cacheDir.mkdirs()
    val zipFile = File(cacheDir, "vlc-$vlcVersion-win64.zip")

    if (!zipFile.exists() || zipFile.length() == 0L) {
        logger.lifecycle("Downloading LibVLC $vlcVersion (Windows x64)…")
        downloadFile(artifact.downloadUrl, zipFile)
    } else {
        logger.lifecycle("Using cached archive ${zipFile.absolutePath}")
    }

    val extractRoot = File(cacheDir, "extract-win64")
    if (extractRoot.exists()) {
        extractRoot.deleteRecursively()
    }
    extractRoot.mkdirs()
    unzip(zipFile, extractRoot)

    val packageDir = extractRoot.listFiles()
        ?.firstOrNull { it.isDirectory && it.name.startsWith("vlc-") }
        ?: throw GradleException("Could not find extracted VLC directory inside ${zipFile.name}")

    if (targetDir.exists()) {
        targetDir.deleteRecursively()
    }
    targetDir.mkdirs()
    packageDir.copyRecursively(targetDir, overwrite = true)
}

fun downloadAndExtractMacVlc(artifact: VlcNativeArtifact, targetDir: File, cacheDir: File) {
    cacheDir.mkdirs()
    val dmgFile = File(cacheDir, "vlc-$vlcVersion-universal.dmg")

    if (!dmgFile.exists() || dmgFile.length() == 0L) {
        logger.lifecycle("Downloading LibVLC $vlcVersion (macOS universal)…")
        downloadFile(artifact.downloadUrl, dmgFile)
    } else {
        logger.lifecycle("Using cached archive ${dmgFile.absolutePath}")
    }

    val mountPoint = File(cacheDir, "vlc-dmg-mount")
    if (mountPoint.exists()) {
        runProcess("hdiutil", "detach", mountPoint.absolutePath, ignoreExitValue = true)
        mountPoint.deleteRecursively()
    }
    mountPoint.mkdirs()

    runProcess(
        "hdiutil",
        "attach",
        dmgFile.absolutePath,
        "-mountpoint",
        mountPoint.absolutePath,
        "-nobrowse",
        "-quiet",
    )

    try {
        val macOsDir = File(mountPoint, "VLC.app/Contents/MacOS")
        if (!macOsDir.isDirectory) {
            throw GradleException("Mounted DMG does not contain VLC.app/Contents/MacOS")
        }
        if (targetDir.exists()) {
            targetDir.deleteRecursively()
        }
        targetDir.mkdirs()
        macOsDir.copyRecursively(targetDir, overwrite = true)
    } finally {
        runProcess("hdiutil", "detach", mountPoint.absolutePath, ignoreExitValue = true)
    }
}

fun downloadFile(url: String, destination: File) {
    destination.parentFile.mkdirs()
    val temp = File(destination.parentFile, "${destination.name}.part")
    if (temp.exists()) {
        temp.delete()
    }
    URI(url).toURL().openStream().use { input ->
        temp.outputStream().use { output -> input.copyTo(output) }
    }
    if (destination.exists()) {
        destination.delete()
    }
    if (!temp.renameTo(destination)) {
        temp.copyTo(destination, overwrite = true)
        temp.delete()
    }
}

fun unzip(zipFile: File, destination: File) {
    ZipInputStream(zipFile.inputStream().buffered()).use { zip ->
        var entry = zip.nextEntry
        while (entry != null) {
            val outFile = File(destination, entry.name).normalize()
            if (!outFile.toPath().startsWith(destination.toPath())) {
                throw GradleException("Zip entry escapes target dir: ${entry.name}")
            }
            if (entry.isDirectory) {
                outFile.mkdirs()
            } else {
                outFile.parentFile.mkdirs()
                outFile.outputStream().use { output -> zip.copyTo(output) }
            }
            zip.closeEntry()
            entry = zip.nextEntry
        }
    }
}

val ensureVlcNatives = tasks.register("ensureVlcNatives") {
    group = "vlc"
    description = "Downloads portable LibVLC into desktopLibs for the host OS when missing"

    val artifact = hostVlcArtifact()
    val targetDir = desktopLibsDir.dir(artifact.folderName).asFile
    val markerFile = File(targetDir, artifact.markerFile)
    val cacheDir = layout.buildDirectory.dir("vlc-download-cache").get().asFile

    outputs.file(markerFile)

    doLast {
        if (containsLibVlc(targetDir, artifact.markerFile)) {
            logger.lifecycle("LibVLC already present at ${targetDir.absolutePath}, skipping download")
            return@doLast
        }

        when {
            System.getProperty("os.name").lowercase().contains("win") -> {
                downloadAndExtractWindowsVlc(artifact, targetDir, cacheDir)
            }
            System.getProperty("os.name").lowercase().contains("mac") -> {
                downloadAndExtractMacVlc(artifact, targetDir, cacheDir)
            }
            else -> {
                throw GradleException(
                    "Automatic LibVLC download is not configured for this Linux host. " +
                        "Place libvlc / plugins under ${targetDir.absolutePath} and re-run.",
                )
            }
        }

        if (!containsLibVlc(targetDir, artifact.markerFile)) {
            throw GradleException(
                "LibVLC download finished but ${artifact.markerFile} was not found in ${targetDir.absolutePath}",
            )
        }
        logger.lifecycle("LibVLC ready at ${targetDir.absolutePath}")
    }
}

compose.desktop {
    application {
        mainClass = "pw.vintr.music.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "VintrMusic"
            packageVersion = "0.6.2"
            description = "Vintr Music"
            copyright = "© Vintr"
            vendor = "Vintr"

            // Portable LibVLC lives under desktopLibs/<os>-<arch>/ (downloaded on demand).
            appResourcesRootDir.set(desktopLibsDir)

            windows {
                menuGroup = "Vintr Music"
                upgradeUuid = "A1B2C3D4-E5F6-7890-ABCD-EF1234567890"
            }
            macOS {
                bundleID = "pw.vintr.music.desktop"
            }
            linux {
                packageName = "vintr-music"
            }
        }
    }
}

tasks.matching { it.name.contains("prepareAppResources", ignoreCase = true) }.configureEach {
    dependsOn(ensureVlcNatives)
}

tasks.matching { it.name.startsWith("package") || it.name.contains("Distributable") }.configureEach {
    dependsOn(ensureVlcNatives)
}

tasks.withType<JavaExec>().configureEach {
    dependsOn(ensureVlcNatives)
    doFirst {
        val artifact = hostVlcArtifact()
        val nativesDir = desktopLibsDir.dir(artifact.folderName).asFile
        if (!containsLibVlc(nativesDir, artifact.markerFile)) {
            throw GradleException(
                "LibVLC natives missing at ${nativesDir.absolutePath}. Run :desktop-app:ensureVlcNatives first.",
            )
        }
        systemProperty("compose.application.resources.dir", nativesDir.absolutePath)
    }
}
