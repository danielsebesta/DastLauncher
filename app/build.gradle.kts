plugins {
    id("dastlauncher.android.application")
    id("dastlauncher.android.compose")
    id("dastlauncher.hilt")
}

android {
    namespace = "dev.sebesta.dastlauncher"

    defaultConfig {
        applicationId = "dev.sebesta.dastlauncher"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
    }
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(project(":data:homerole"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)

    testImplementation(project(":core:testing"))
    testImplementation(libs.turbine)
}
