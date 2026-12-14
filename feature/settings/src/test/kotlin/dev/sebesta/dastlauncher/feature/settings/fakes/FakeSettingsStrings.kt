package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.feature.settings.search.SettingsStrings

/** Only the strings a test names can be found. */
internal class FakeSettingsStrings(private val texts: Map<Int, String> = emptyMap()) : SettingsStrings {
    override fun texts(id: Int): List<String> = listOfNotNull(texts[id])
}
