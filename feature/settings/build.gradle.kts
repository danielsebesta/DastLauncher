plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.feature.settings"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:datastore"))
    implementation(project(":core:gestures"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:model"))
    implementation(project(":core:ui"))
    implementation(project(":data:apps"))
    implementation(project(":data:backup"))
    implementation(project(":data:homerole"))
    implementation(project(":data:icons"))
    implementation(project(":data:library"))
    implementation(project(":data:media"))
    implementation(project(":data:notifications"))
    implementation(project(":data:search"))
    implementation(project(":data:shortcuts"))
    implementation(project(":data:settings"))
    implementation(project(":data:usage"))
    implementation(project(":data:usagebreaker"))
    implementation(project(":data:widgets"))
    implementation(project(":feature:glance"))
    implementation(project(":feature:usagebreaker"))
    implementation(project(":feature:widgets"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.materialkolor)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)

    testImplementation(project(":core:testing"))
    testImplementation(libs.turbine)
}
