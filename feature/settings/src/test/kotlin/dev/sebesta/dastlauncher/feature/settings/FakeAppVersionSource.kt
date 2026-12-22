package dev.sebesta.dastlauncher.feature.settings

internal class FakeAppVersionSource(
    private val name: String = "0.1.0",
    private val code: Int = 1,
) : AppVersionSource {
    override fun versionName(): String = name

    override fun versionCode(): Int = code
}
