plugins {
    id("dastlauncher.android.application")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
    id("dastlauncher.android.baselineprofile")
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
        // R8 shrinks, optimises and obfuscates what ships and what the benchmark measures: an unshrunk Compose build
        // loads several times the dex at start, so its timings describe a build nobody installs.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }

        // What `:benchmark` measures: the release build, signed with the debug key so a device installs it without a
        // keystore. It stays non-debuggable, because a debuggable build reports no trustworthy timings.
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    testOptions.unitTests.isIncludeAndroidResources = true
}

dependencies {
    baselineProfile(project(":benchmark"))

    implementation(project(":core:common"))
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))
    implementation(project(":data:apps"))
    implementation(project(":data:homerole"))
    implementation(project(":data:icons"))
    implementation(project(":data:library"))
    implementation(project(":data:notifications"))
    implementation(project(":data:search"))
    implementation(project(":data:settings"))
    implementation(project(":data:shortcuts"))
    implementation(project(":data:widgets"))
    implementation(project(":feature:glance"))
    implementation(project(":feature:home"))
    implementation(project(":feature:search"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:widgets"))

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
