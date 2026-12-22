package dev.sebesta.dastlauncher.feature.settings.whatsnew

internal class FakeSeenChangelog(var version: Int? = null) : SeenChangelog {
    override suspend fun lastSeen(): Int? = version

    override suspend fun markSeen(versionCode: Int) {
        version = versionCode
    }
}
