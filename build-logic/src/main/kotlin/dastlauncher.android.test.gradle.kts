plugins {
    id("com.android.test")
    id("dastlauncher.detekt")
    id("dastlauncher.spotless")
}

android {
    configureAndroid(this)
}
