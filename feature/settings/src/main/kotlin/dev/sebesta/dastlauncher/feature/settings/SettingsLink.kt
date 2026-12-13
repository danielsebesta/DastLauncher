package dev.sebesta.dastlauncher.feature.settings

/** A page the host opens in the browser: DastLauncher only hands the address over and has no network access itself. */
enum class SettingsLink(val url: String) {
    Changelog("https://github.com/danielsebesta/DastLauncher/releases"),
    Licence("https://www.apache.org/licenses/LICENSE-2.0"),
    SourceCode("https://github.com/danielsebesta/DastLauncher"),
}
