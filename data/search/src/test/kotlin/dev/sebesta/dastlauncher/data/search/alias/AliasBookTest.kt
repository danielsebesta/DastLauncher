package dev.sebesta.dastlauncher.data.search.alias

import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import dev.sebesta.dastlauncher.data.search.rank.EntryMatcher
import dev.sebesta.dastlauncher.data.search.rank.IndexedEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class AliasBookTest {
    private val bank = AliasTarget(SearchSource.Apps, "com.bank/.Main")
    private val mail = AliasTarget(SearchSource.Apps, "com.mail/.Main")

    private fun bookOf(vararg aliases: EntryAlias): AliasBook =
        aliases.fold(AliasBook.Empty) { book, alias -> book.add(alias) ?: error("refused: $alias") }

    @Test
    fun `an alias finds its entry through the existing matcher`() {
        val book = bookOf(EntryAlias(bank, "banka", AliasKind.Alias))
        val entry = book.applyTo(SearchEntry(SearchSource.Apps, bank.id, "ČSOB Smart"))
        val normalizer = TextNormalizer()
        val match = EntryMatcher.match(SearchQuery("banka", normalizer), IndexedEntry(entry, normalizer))
        assertNotNull(match)
        assertEquals(MatchTier.Exact, match?.tier)
        assertEquals(FieldRole.Alias, match?.role)
    }

    @Test
    fun `a tag is one field on every entry carrying it`() {
        val book = bookOf(
            EntryAlias(bank, "práce", AliasKind.Tag),
            EntryAlias(mail, "práce", AliasKind.Tag),
        )
        assertEquals(listOf(bank, mail), book.targetsWithTag("PRACE"))
        assertEquals(listOf("práce"), book.allTags())
        assertEquals(FieldRole.Tag, book.fieldsFor(mail).single().role)
    }

    @Test
    fun `invalid and folded-duplicate texts are refused`() {
        val book = bookOf(EntryAlias(bank, "Práce", AliasKind.Tag))
        assertNull(book.add(EntryAlias(bank, "prace", AliasKind.Alias)))
        assertNull(book.add(EntryAlias(bank, "  ", AliasKind.Alias)))
        assertNull(book.add(EntryAlias(bank, "/settings", AliasKind.Alias)))
        assertNull(book.add(EntryAlias(bank, "x".repeat(AliasBook.MAX_TEXT_LENGTH + 1), AliasKind.Alias)))
        assertNull(book.add(EntryAlias(AliasTarget(SearchSource.Apps, " "), "ok", AliasKind.Alias)))
    }

    @Test
    fun `caps hold per target`() {
        var book = AliasBook.Empty
        repeat(AliasBook.MAX_PER_TARGET) { index ->
            book = book.add(EntryAlias(bank, "alias$index", AliasKind.Alias)) ?: error("refused $index")
        }
        assertNull(book.add(EntryAlias(bank, "one more", AliasKind.Tag)))
        assertNotNull(book.add(EntryAlias(mail, "one more", AliasKind.Tag)))
    }

    @Test
    fun `remove and removeTarget leave the rest`() {
        val book = bookOf(
            EntryAlias(bank, "banka", AliasKind.Alias),
            EntryAlias(bank, "práce", AliasKind.Tag),
            EntryAlias(mail, "práce", AliasKind.Tag),
        )
        assertEquals(2, book.remove(bank, "BANKA").aliases.size)
        assertEquals(listOf(mail), book.removeTarget(bank).aliases.map { it.target })
    }

    @Test
    fun `applyTo is identity without aliases and skips a repeated provider synonym`() {
        val plain = SearchEntry(SearchSource.Apps, bank.id, "Bank")
        assertSame(plain, AliasBook.Empty.applyTo(plain))
        val withSynonym = SearchEntry(
            SearchSource.Apps,
            bank.id,
            "Bank",
            fields = listOf(SearchField("banka", FieldRole.Other)),
        )
        val book = bookOf(EntryAlias(bank, "banka", AliasKind.Alias))
        assertSame(withSynonym, book.applyTo(withSynonym))
    }

    @Test
    fun `encode and decode round trip, damaged lines skipped`() {
        val book = bookOf(
            EntryAlias(bank, "moje banka", AliasKind.Alias),
            EntryAlias(mail, "práce\tdoma", AliasKind.Tag),
        )
        val unknownSource = listOf("Alias", "Nope", "x", "y").joinToString("\t")
        val decoded = AliasBook.decode(listOf(book.encode(), "garbage line", unknownSource).joinToString("\n"))
        assertEquals(book.aliases, decoded.aliases)
    }
}
