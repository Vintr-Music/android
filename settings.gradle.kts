pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "VintrMusic"

include("app")
include("core:ui")
include("core:navigation")
include("core:domain")
include("core:data")
include("core:network")
include("core:database")
include("core:presentation")
include("core:audio")
include("core:tools")
include("desktop-app")
