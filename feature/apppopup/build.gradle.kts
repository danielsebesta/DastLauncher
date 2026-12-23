plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.feature.apppopup"

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:model"))
    implementation(project(":core:ui"))
    implementation(project(":data:icons"))
    implementation(libs.androidx.activity.compose)
    api(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.compose.material.icons.extended)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
}
