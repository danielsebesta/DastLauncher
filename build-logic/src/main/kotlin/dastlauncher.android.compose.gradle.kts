import com.android.build.api.dsl.CommonExtension

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<CommonExtension> {
    buildFeatures.compose = true
}

dependencies {
    val composeBom = platform(libs.library("androidx-compose-bom"))
    "implementation"(composeBom)
    "implementation"(libs.library("androidx-compose-material3"))
    "implementation"(libs.library("androidx-compose-ui-tooling-preview"))
    "debugImplementation"(libs.library("androidx-compose-ui-tooling"))
}
