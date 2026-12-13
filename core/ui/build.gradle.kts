plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
}

android {
    namespace = "dev.sebesta.dastlauncher.core.ui"

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    api(project(":core:designsystem"))
    api(project(":data:homerole"))
    api(project(":data:icons"))
    implementation(project(":data:notifications"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.coil.compose)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(project(":core:testing"))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
