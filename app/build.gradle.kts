plugins {
    id("dastlauncher.android.application")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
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

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":data:apps"))
    implementation(project(":data:homerole"))
    implementation(project(":data:icons"))
    implementation(project(":data:library"))
    implementation(project(":data:notifications"))
    implementation(project(":feature:glance"))
    implementation(project(":feature:home"))
    implementation(project(":feature:search"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(project(":core:testing"))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
    testImplementation(libs.turbine)
}
