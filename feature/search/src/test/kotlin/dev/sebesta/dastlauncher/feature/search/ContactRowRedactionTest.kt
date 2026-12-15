package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Search rule 72 and the notifications spec's rule 36: a contact's name, number and lookup URI never reach a log line,
 * a crash report or a test message, so the row prints none of them.
 */
class ContactRowRedactionTest {
    private val row = SearchRow.Contact(
        lookupUri = "content://com.android.contacts/contacts/lookup/0r1-2A3B/42",
        name = "Petr Novák",
        number = "+420 777 123 456",
        usageKey = UsageKey(UsageKind.Contact, "0r1-2A3B"),
    )

    @Test
    fun `the printed row carries no name, number or lookup uri`() {
        val printed = row.toString()

        assertFalse(printed.contains("Novák"))
        assertFalse(printed.contains("777"))
        assertFalse(printed.contains("lookup"))
        assertFalse(printed.contains("42"))
        assertEquals("Contact(redacted, usageKey=${row.usageKey})", printed)
    }

    @Test
    fun `data class equality and the key still work`() {
        assertEquals("contact:${row.lookupUri}", row.key)
        assertEquals(row, row.copy())
    }
}
