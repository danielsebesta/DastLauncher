package dev.sebesta.dastlauncher.feature.settings

interface AppVersionSource {
    fun versionName(): String

    fun versionCode(): Int
}
