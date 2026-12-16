package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.ResultBlock
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Search rule 72 and the notifications spec's rule 36: a contact's name, number, lookup URI and photo URI never reach a
 * log line, a crash report or a test message, so the row prints none of them.
 */
class ContactRowRedactionTest {
    private val row = SearchRow.Contact(
        lookupUri = "content://com.android.contacts/contacts/lookup/0r1-2A3B/42",
        name = "Petr Novák",
        number = "+420 777 123 456",
        usageKey = UsageKey(UsageKind.Contact, "0r1-2A3B"),
        photoUri = "content://com.android.contacts/contacts/42/photo",
        photoId = "991",
    )

    @Test
    fun `the printed row carries no name, number, lookup uri or photo reference`() {
        val printed = row.toString()

        assertFalse(printed.contains("Novák"))
        assertFalse(printed.contains("777"))
        assertFalse(printed.contains("lookup"))
        assertFalse(printed.contains("42"))
        assertFalse(printed.contains("photo"))
        assertFalse(printed.contains("991"))
        assertEquals("Contact(redacted, usageKey=${row.usageKey})", printed)
    }

    @Test
    fun `data class equality and the key still work`() {
        assertEquals("contact:${row.lookupUri}", row.key)
        assertEquals(row, row.copy())
    }

    @Test
    fun `response mapper carries contact photo uri and photo id through`() {
        val entry = SearchEntry(
            source = SearchSource.Contacts,
            id = row.lookupUri,
            title = row.name,
            subtitle = row.number,
            usageKey = row.usageKey,
            photoUri = row.photoUri,
            photoId = row.photoId,
        )
        val result = EntryResult(
            entry = entry,
            match = FieldMatch(MatchTier.Prefix, FieldRole.Shown, 0, 0, 0, emptyList()),
            usageLevel = 0,
        )
        val response = SearchResponse(
            text = "petr",
            blocks = listOf(ResultBlock(SearchSource.Contacts, listOf(result))),
            chips = emptyList(),
            bestMatch = null,
            isBestMatchFinal = true,
            isComplete = true,
        )
        val index = AppIndex(
            status = AppIndexStatus.Ready,
            sections = emptyList(),
            profiles = emptyList(),
            canPauseProfiles = false,
            privateSpace = null,
        )

        val mapped = SearchResponseMapper(index).map(response, emptyList(), null)
        val block = (mapped.body as SearchBody.Results).blocks.single() as SearchBlock.Rows
        val mappedRow = block.rows.single() as SearchRow.Contact

        assertEquals(row.photoUri, mappedRow.photoUri)
        assertEquals(row.photoId, mappedRow.photoId)
    }
}
