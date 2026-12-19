package dev.sebesta.dastlauncher.data.apps

internal class FakeLauncherSettingsOpener : LauncherSettingsOpener {
    var opens = 0
    var succeeds = true

    override fun open(): Boolean {
        opens++
        return succeeds
    }
}
