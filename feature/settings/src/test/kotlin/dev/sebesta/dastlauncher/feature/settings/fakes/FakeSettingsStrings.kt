package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.feature.settings.search.SettingsStrings

internal class FakeSettingsStrings(private val texts: Map<Int, String> = emptyMap()) : SettingsStrings {
    override fun texts(id: Int): List<String> = listOfNotNull(texts[id])
}
