package dev.sebesta.dastlauncher.data.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CustomLabelAndFolderNameTextTest {
    @Test
    fun `blank custom label text clears the label`() {
        for (raw in listOf("", " ", "   ", "\t", "\n", " \t\n ")) {
            assertEquals(CustomLabelText.Clear, customLabelText(raw))
        }
    }

    @Test
    fun `custom label text is trimmed and inner spacing is kept`() {
        assertEquals(CustomLabelText.Value("Kalendář"), customLabelText("  Kalendář  "))
        assertEquals(CustomLabelText.Value("My  Bank"), customLabelText("\n My  Bank \t"))
        assertEquals(CustomLabelText.Value("a"), customLabelText(" a "))
    }

    @Test
    fun `custom label length limit applies after trimming`() {
        val atLimit = "x".repeat(MAX_CUSTOM_LABEL_LENGTH)
        assertEquals(CustomLabelText.Value(atLimit), customLabelText(atLimit))
        assertEquals(CustomLabelText.Value(atLimit), customLabelText("   $atLimit   "))
        assertEquals(CustomLabelText.Rejected, customLabelText("x".repeat(MAX_CUSTOM_LABEL_LENGTH + 1)))
        assertEquals(CustomLabelText.Rejected, customLabelText(" ${"x".repeat(MAX_CUSTOM_LABEL_LENGTH + 1)} "))
    }

    @Test
    fun `custom label limits are the documented sheet limits`() {
        assertEquals(50, MAX_CUSTOM_LABEL_LENGTH)
        assertEquals(30, MAX_FOLDER_NAME_LENGTH)
    }

    @Test
    fun `folder name must stay non empty after trimming`() {
        for (raw in listOf("", " ", "\t\n")) {
            assertNull(normalisedFolderName(raw))
        }
        assertEquals("Trips", normalisedFolderName("  Trips  "))
        assertEquals("Days out", normalisedFolderName("\nDays out\t"))
    }

    @Test
    fun `folder name length limit applies after trimming`() {
        val atLimit = "y".repeat(MAX_FOLDER_NAME_LENGTH)
        assertEquals(atLimit, normalisedFolderName(atLimit))
        assertEquals(atLimit, normalisedFolderName("  $atLimit  "))
        assertNull(normalisedFolderName("y".repeat(MAX_FOLDER_NAME_LENGTH + 1)))
    }
}
