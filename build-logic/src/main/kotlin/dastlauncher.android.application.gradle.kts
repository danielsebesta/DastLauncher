plugins {
    id("com.android.application")
}

android {
    configureAndroid(this)
    defaultConfig.targetSdk = libs.versionNumber("androidTargetSdk")
}
