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
include("feature:home:api")
include("feature:home:impl")
include("feature:search:api")
include("feature:search:impl")
include("feature:library:api")
include("feature:library:impl")
include("feature:artist-list:api")
include("feature:artist-list:impl")
include("common:favorite")
include("common:player")
include("feature:favorite:album-favorite-list:api")
include("feature:favorite:album-favorite-list:impl")
include("feature:favorite:artist-favorite-list:api")
include("feature:favorite:artist-favorite-list:impl")
include("feature:playlist:api")
include("feature:playlist:impl")
include("feature:server:api")
include("feature:server:impl")
include("feature:now-playing:api")
include("feature:now-playing:impl")
include("feature:album-details:api")
include("feature:album-details:impl")
include("feature:artist-details:api")
include("feature:artist-details:impl")
include("feature:action-sheet:track:api")
include("feature:action-sheet:track:impl")
include("feature:action-sheet:album:api")
include("feature:action-sheet:album:impl")
include("feature:menu:api")
include("feature:menu:impl")
include("feature:settings:api")
include("feature:settings:impl")
include("feature:equalizer:api")
include("feature:equalizer:impl")
include("desktop-app")
