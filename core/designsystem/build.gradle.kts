plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
}

android {
    namespace = "dev.sebesta.dastlauncher.core.designsystem"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.materialkolor)

    debugImplementation(libs.androidx.activity.compose)
    testImplementation(project(":core:testing"))
}
