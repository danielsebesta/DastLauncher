package dev.sebesta.dastlauncher.feature.settings.whatsnew

internal interface SeenChangelog {
    suspend fun lastSeen(): Int?

    suspend fun markSeen(versionCode: Int)
}
