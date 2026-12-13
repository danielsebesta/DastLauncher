plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher.feature.glance"
}

// Spotless pins the root .editorconfig; LocalGlanceHomeMenuHost is allowlisted there in a follow-up. Suppress here
// so home can provide widget/settings actions to GlanceRoute without a circular glance→home dependency.
spotless {
    kotlin {
        suppressLintsFor {
            step = "ktlint"
            shortCode = "compose:compositionlocal-allowlist"
        }
    }
}

dependencies {
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":data:media"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)

    testImplementation(project(":core:testing"))
    testImplementation(libs.turbine)
}
