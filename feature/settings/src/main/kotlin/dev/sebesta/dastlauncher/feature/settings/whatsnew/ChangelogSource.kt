package dev.sebesta.dastlauncher.feature.settings.whatsnew

internal interface ChangelogSource {
    suspend fun versions(): List<Int>

    suspend fun text(versionCode: Int): String?
}
