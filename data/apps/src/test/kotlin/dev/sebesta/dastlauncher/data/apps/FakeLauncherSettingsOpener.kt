package dev.sebesta.dastlauncher.data.apps

/** Records settings opens. Succeeds unless [succeeds] was turned off. */
internal class FakeLauncherSettingsOpener : LauncherSettingsOpener {
    var opens = 0
    var succeeds = true

    override fun open(): Boolean {
        opens++
        return succeeds
    }
}
