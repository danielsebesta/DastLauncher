package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.support.withTransliteration
import dev.sebesta.dastlauncher.data.search.tools.NumberTools
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ToolsAboveAppsTest {
    private val names = listOf(
        "2048", "3D", "3d", "e", "z", "ze", "Max", "Pi", "Bin", "Dec", "Hex", "Oct", "Pie", "ee", "Tan", "Sin", "Log",
        "Abs", "Base", "Not", "And", "Or", "Xor", "Mod", "Of", "True", "7-Zip", "1Password", "9GAG", "4K Video",
        "360 Security", "Pi Network", "E-shop", "X", "Z1", "100 Days", "15 min", "3 Ds", "Base 2", "Hex to bin",
        "Max to Pi", "Sin City", "Max Payne 3", "Pie Launcher", "Kalkulačka", "Hodiny", "Mapy", "1 in", "5 h",
    )

    private fun leading(locale: Locale): List<String> = runBlocking {
        val numbers = NumberTools(locale)
        val tools = ToolsProvider({ numbers })
        names.filter { name ->
            tools.search(SearchQuery(name, withTransliteration)).first().any { (it as? ToolResult)?.leads == true }
        }
    }

    @Test
    fun `app names and ordinary words raise no answer above the apps`() {
        assertEquals(emptyList<String>(), leading(Locale.US))
        assertEquals(emptyList<String>(), leading(Locale.forLanguageTag("cs-CZ")))
    }
}
