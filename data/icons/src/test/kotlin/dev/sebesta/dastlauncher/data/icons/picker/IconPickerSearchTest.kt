package dev.sebesta.dastlauncher.data.icons.picker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconPickerSearchTest {
    private val symbols = IconPickerCatalog.symbols(labelOf = { it.name.replace('_', ' ') })
    private val pack = IconPickerCatalog.packDrawables(
        packPackage = "com.example.pack",
        themed = false,
        drawableNames = listOf("com_whatsapp", "com_google_android_gm", "org_telegram_messenger"),
    )

    private fun names(items: List<IconPickerItem>): List<String> = items.map { it.key }

    @Test
    fun `empty query returns the catalogue untouched`() {
        assertEquals(symbols, IconPickerSearch.search(symbols, ""))
        assertEquals(symbols, IconPickerSearch.search(symbols, "   "))
    }

    @Test
    fun `name prefix beats synonym and both are found`() {
        val results = IconPickerSearch.search(symbols, "mail")
        assertEquals("sym:mail", results.first().key)
        val bySynonym = IconPickerSearch.search(symbols, "message")
        assertTrue(bySynonym.any { it.key == "sym:mail" })
        assertTrue(bySynonym.any { it.key == "sym:chat" })
    }

    @Test
    fun `synonym finds the glyph whose label says something else`() {
        val results = IconPickerSearch.search(symbols, "wallet")
        assertTrue(results.any { it.key == "sym:account_balance_wallet" })
        val money = IconPickerSearch.search(symbols, "money")
        assertTrue(money.any { it.key == "sym:savings" })
        assertTrue(money.any { it.key == "sym:credit_card" })
    }

    @Test
    fun `accents and case are ignored`() {
        val items = listOf(
            IconPickerItem.Symbol("photo_camera", label = "Fotoaparát"),
            IconPickerItem.Symbol("image", label = "Obrázek"),
        )
        assertEquals(listOf("sym:photo_camera"), names(IconPickerSearch.search(items, "FOTOAPARAT")))
        assertEquals(listOf("sym:image"), names(IconPickerSearch.search(items, "obrazek")))
    }

    @Test
    fun `every query word must match`() {
        val results = IconPickerSearch.search(symbols, "photo camera")
        assertEquals(listOf("sym:photo_camera"), names(results))
        assertTrue(IconPickerSearch.search(symbols, "photo banana").isEmpty())
    }

    @Test
    fun `pack drawable names answer to their parts`() {
        assertEquals(
            listOf("pack:com.example.pack/com_whatsapp"),
            names(IconPickerSearch.search(pack, "whatsapp")),
        )
        assertEquals(
            listOf("pack:com.example.pack/com_google_android_gm"),
            names(IconPickerSearch.search(pack, "google gm")),
        )
    }

    @Test
    fun `glob stars and question marks anchor against the compact name`() {
        assertTrue(names(IconPickerSearch.search(symbols, "ph*ne")).contains("sym:phone"))
        assertTrue(names(IconPickerSearch.search(symbols, "*mail")).contains("sym:mail"))
        assertTrue(names(IconPickerSearch.search(symbols, "m?il")).contains("sym:mail"))
        assertTrue(IconPickerSearch.search(symbols, "zzz*").isEmpty())
    }

    @Test
    fun `category terms boost but never filter`() {
        val plain = IconPickerSearch.search(symbols, "note")
        val boosted = IconPickerSearch.search(
            symbols,
            "note",
            preferredTerms = MaterialSymbolSynonyms.categoryTerms(
                android.content.pm.ApplicationInfo.CATEGORY_AUDIO,
            ),
        )
        // Same set either way; the audio glyph only moves up.
        assertEquals(names(plain).toSet(), names(boosted).toSet())
        assertTrue(
            names(boosted).indexOf("sym:music_note") <= names(plain).indexOf("sym:music_note"),
        )
    }

    @Test
    fun `no match is an empty list the empty state can act on`() {
        assertTrue(IconPickerSearch.search(symbols, "banana").isEmpty())
        assertTrue(IconPickerSearch.search(pack, "banana").isEmpty())
    }

    @Test
    fun `ranking is stable across keystrokes`() {
        val first = names(IconPickerSearch.search(symbols, "c"))
        val second = names(IconPickerSearch.search(symbols, "c"))
        assertEquals(first, second)
    }
}
