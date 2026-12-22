package dev.sebesta.dastlauncher.feature.settings.whatsnew

internal class FakeChangelogSource(private val texts: Map<Int, String>) : ChangelogSource {
    override suspend fun versions(): List<Int> = texts.keys.sortedDescending()

    override suspend fun text(versionCode: Int): String? = texts[versionCode]
}
