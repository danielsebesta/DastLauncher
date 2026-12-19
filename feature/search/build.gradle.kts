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
    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":data:apps"))
    implementation(project(":data:icons"))
    // ModesStore, for keeping mode-hidden apps out of the empty-query
    // suggestions; explicit, not left to a transitive re-export.
    implementation(project(":data:library"))
    implementation(project(":data:search"))
    implementation(project(":data:settings"))
    implementation(project(":data:usage"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.coil.compose)

    testImplementation(project(":core:testing"))
    testImplementation(libs.turbine)
}
