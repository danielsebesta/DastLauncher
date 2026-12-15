package dev.sebesta.dastlauncher.data.search.command

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchCommandParserTest {
    @Test
    fun `a slash query naming a command parses`() {
        assertEquals(SearchCommand.OpenSettings, SearchCommandParser.parse("/settings"))
        assertEquals(SearchCommand.ToggleRail, SearchCommandParser.parse("/rail"))
        assertEquals(SearchCommand.NextThemeStyle, SearchCommandParser.parse("/theme"))
        assertEquals(SearchCommand.NextThemeStyle, SearchCommandParser.parse("/theme-style"))
    }

    @Test
    fun `aliases run the same command`() {
        assertEquals(SearchCommand.OpenSettings, SearchCommandParser.parse("/setting"))
        assertEquals(SearchCommand.OpenSettings, SearchCommandParser.parse("/preferences"))
        assertEquals(SearchCommand.NextThemeStyle, SearchCommandParser.parse("/style"))
    }

    @Test
    fun `matching ignores case and anything that is not a letter or digit`() {
        assertEquals(SearchCommand.OpenSettings, SearchCommandParser.parse("/SETTINGS"))
        assertEquals(SearchCommand.OpenSettings, SearchCommandParser.parse("/set tings"))
        assertEquals(SearchCommand.OpenSettings, SearchCommandParser.parse("/ settings "))
        assertEquals(SearchCommand.NextThemeStyle, SearchCommandParser.parse("/Theme Style"))
        assertEquals(SearchCommand.ToggleRail, SearchCommandParser.parse("  /rail  "))
    }

    @Test
    fun `a second slash does not stop the match`() {
        assertEquals(SearchCommand.OpenSettings, SearchCommandParser.parse("//settings"))
    }

    @Test
    fun `anything that is not exactly a command name is not a command`() {
        assertNull(SearchCommandParser.parse("/"))
        assertNull(SearchCommandParser.parse("/ "))
        assertNull(SearchCommandParser.parse("/unknown"))
        assertNull(SearchCommandParser.parse("/settings now"))
        assertNull(SearchCommandParser.parse("settings"))
        assertNull(SearchCommandParser.parse(""))
        assertNull(SearchCommandParser.parse("   "))
    }

    @Test
    fun `a lone slash completes to every command`() {
        assertEquals(SearchCommand.entries.toList(), SearchCommandParser.complete("/"))
        assertEquals(SearchCommand.entries.toList(), SearchCommandParser.complete(" / "))
    }

    @Test
    fun `a partial name completes to the commands it could still become`() {
        assertEquals(
            listOf(SearchCommand.OpenSettings, SearchCommand.NextThemeStyle),
            SearchCommandParser.complete("/s"),
        )
        assertEquals(listOf(SearchCommand.ToggleRail), SearchCommandParser.complete("/RA"))
    }

    @Test
    fun `text that cannot become a command completes to nothing`() {
        assertEquals(emptyList<SearchCommand>(), SearchCommandParser.complete("settings"))
        assertEquals(emptyList<SearchCommand>(), SearchCommandParser.complete("/settings now"))
        assertEquals(emptyList<SearchCommand>(), SearchCommandParser.complete("/5+3"))
        assertEquals(emptyList<SearchCommand>(), SearchCommandParser.complete(""))
    }
}
