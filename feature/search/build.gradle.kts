plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.feature.search"
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":data:apps"))
    implementation(project(":data:icons"))
    implementation(project(":data:search"))
    implementation(project(":data:settings"))
    implementation(project(":data:usage"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)

    testImplementation(project(":core:testing"))
    testImplementation(libs.turbine)
}
