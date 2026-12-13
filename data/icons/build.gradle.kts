plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.data.icons"

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    api(project(":core:designsystem"))
    api(project(":core:model"))
    api(libs.coil.core)
    api(libs.kotlinx.coroutines.core)
    implementation(project(":core:common"))
    implementation(project(":core:datastore"))
    implementation(project(":core:ui"))
    implementation(project(":data:settings"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.coil.compose)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(project(":core:testing"))
    testImplementation(libs.androidx.activity.compose)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
}
