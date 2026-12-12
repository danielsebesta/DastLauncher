plugins {
    id("com.android.application")
    id("dastlauncher.detekt")
    id("dastlauncher.spotless")
}

android {
    configureAndroid(this)
    defaultConfig.targetSdk = libs.versionNumber("androidTargetSdk")
}
