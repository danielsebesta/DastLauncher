package dev.sebesta.dastlauncher.core.ui.notifications

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class InitialsTest {
    @Test
    fun theFirstAndTheLastNameGiveTheInitials() {
        assertEquals("AN", initials("Alice Nováková"))
        assertEquals("JN", initials("Jan Amos Novák"))
        assertEquals("A", initials("alice"))
    }

    @Test
    fun signsAndEmojiAreSkipped() {
        assertEquals("OD", initials("#obecné (Dast)"))
        assertEquals("R", initials("🏠 Rodina"))
        assertEquals("", initials("🎉🎉"))
        assertEquals("", initials("  "))
    }

    @Test
    fun lettersOfOtherScriptsStayWhole() {
        assertEquals("ОШ", initials("Олена Шевченко"))
        assertEquals("אכ", initials("אורי כהן"))
    }

    private fun initials(name: String) = initialsOf(name, Locale.ROOT)
}
