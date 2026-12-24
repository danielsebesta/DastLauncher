plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
}

android {
    namespace = "dev.sebesta.dastlauncher.core.designsystem"
}

spotless {
    kotlin {
        suppressLintsFor {
            step = "ktlint"
            shortCode = "compose:compositionlocal-allowlist"
        }
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.materialkolor)

    testImplementation(project(":core:testing"))
}
