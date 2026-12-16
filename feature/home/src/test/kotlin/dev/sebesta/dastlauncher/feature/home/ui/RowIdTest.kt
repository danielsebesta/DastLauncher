package dev.sebesta.dastlauncher.feature.home.ui

import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The Folder popup draws a member's real icon from the entry its row id names (app-popup rule 36). */
class RowIdTest {
    @Test
    fun aRowIdNamesBackTheEntryItWasMadeFrom() {
        val id = AppEntryId("com.example.camera", "com.example.camera.MainActivity", 10L)

        assertEquals(id, entryIdOf(rowId(id)))
    }

    @Test
    fun somethingThatIsNotARowIdNamesNoEntry() {
        assertNull(entryIdOf("Docs"))
        assertNull(entryIdOf("com.example/Main/personal"))
        assertNull(entryIdOf("a/b/1/extra"))
    }
}
