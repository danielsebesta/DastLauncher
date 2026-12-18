plugins {
    id("dastlauncher.android.library")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
}

android {
    namespace = "dev.sebesta.dastlauncher.core.designsystem"
}

// App-wide theme preferences intentionally cross component boundaries through theme-owned composition locals.
spotless {
    kotlin {
        suppressLintsFor {
            step = "ktlint"
            shortCode = "compose:compositionlocal-allowlist"
        }
    }
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.materialkolor)

    debugImplementation(libs.androidx.activity.compose)
    testImplementation(project(":core:testing"))
}
