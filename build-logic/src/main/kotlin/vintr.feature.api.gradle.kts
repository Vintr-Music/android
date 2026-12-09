import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    id("vintr.kmp.library")
}

extensions.configure<KotlinMultiplatformExtension>("kotlin") {
    sourceSets.commonMain.dependencies {
        implementation(project(":core:navigation"))
        implementation(project(":core:domain"))
    }
}
