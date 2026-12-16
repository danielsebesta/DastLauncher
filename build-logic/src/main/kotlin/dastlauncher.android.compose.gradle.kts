import com.android.build.api.dsl.CommonExtension

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<CommonExtension> {
    buildFeatures.compose = true
}

composeCompiler {
    stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("config/compose/stability.conf"))
    // `-Pdastlauncher.composeReports` writes the compiler's stability reports and metrics to build/compose-reports,
    // to find unstable parameters. Off by default: the reports cost compile time.
    if (providers.gradleProperty("dastlauncher.composeReports").isPresent) {
        reportsDestination = layout.buildDirectory.dir("compose-reports")
        metricsDestination = layout.buildDirectory.dir("compose-reports")
    }
}

dependencies {
    val composeBom = platform(libs.library("androidx-compose-bom"))
    "implementation"(composeBom)
    "implementation"(libs.library("androidx-compose-material3"))
    "implementation"(libs.library("androidx-compose-ui-tooling-preview"))
    "debugImplementation"(libs.library("androidx-compose-ui-tooling"))
}
