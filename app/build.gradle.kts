plugins {
    id("dastlauncher.android.application")
    id("dastlauncher.android.compose")
    id("dastlauncher.android.roborazzi")
    id("dastlauncher.android.baselineprofile")
    id("dastlauncher.hilt")
}

abstract class PackChangelogs : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val changelogs: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @get:Inject
    abstract val files: FileSystemOperations

    @TaskAction
    fun pack() {
        files.sync {
            into(output)
            changelogs.forEach { file ->
                from(file) { into("changelogs/${file.parentFile.parentFile.name}") }
            }
        }
    }
}

val packChangelogs = tasks.register<PackChangelogs>("packChangelogs") {
    changelogs.from(rootProject.fileTree("fastlane/metadata/android") { include("*/changelogs/*.txt") })
}

androidComponents {
    onVariants { it.sources.assets?.addGeneratedSourceDirectory(packChangelogs, PackChangelogs::output) }
}

val releaseKeystorePath = providers.environmentVariable("RELEASE_KEYSTORE_PATH").map { it.trim() }.orNull
val releaseKeystorePassword = providers.environmentVariable("RELEASE_KEYSTORE_PASSWORD").map { it.trim() }.orNull
val releaseKeyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").map { it.trim() }.orNull
val releaseKeyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").map { it.trim() }.orNull
val releaseSigningAvailable = listOf(releaseKeystorePath, releaseKeystorePassword, releaseKeyAlias, releaseKeyPassword)
    .all { !it.isNullOrEmpty() }

android {
    namespace = "dev.sebesta.dastlauncher"

    defaultConfig {
        applicationId = "dev.sebesta.dastlauncher"
        versionCode = 11
        versionName = "0.1.10"
    }

    signingConfigs {
        if (releaseSigningAvailable) {
            create("release") {
                storeFile = file(releaseKeystorePath!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }

        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    sourceSets.getByName("benchmark").baselineProfiles.srcDir("src/release/generated/baselineProfiles")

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
