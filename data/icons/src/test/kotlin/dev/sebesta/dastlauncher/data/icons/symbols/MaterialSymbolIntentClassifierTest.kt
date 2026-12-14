package dev.sebesta.dastlauncher.data.icons.symbols

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MaterialSymbolIntentClassifierTest {
    @Test
    fun `the first matching standard intent determines the glyph and is cached`() {
        val calls = mutableListOf<SymbolIntentQuery>()
        val classifier = MaterialSymbolIntentClassifier(
            SymbolIntentResolver { _, query ->
                calls += query
                query.action == "android.intent.action.SENDTO" && query.data == "mailto:"
            },
        )

        assertEquals("mail", classifier.symbolFor("org.example.mail"))
        val firstCount = calls.size
        assertEquals("mail", classifier.symbolFor("org.example.mail"))
        assertEquals(firstCount, calls.size)
    }

    @Test
    fun `an unmapped package is cached until its package changes`() {
        var matches = false
        val classifier = MaterialSymbolIntentClassifier(SymbolIntentResolver { _, _ -> matches })
        assertNull(classifier.symbolFor("org.example.unknown"))

        matches = true
        assertNull(classifier.symbolFor("org.example.unknown"))

        classifier.forget("org.example.unknown")
        assertEquals("phone", classifier.symbolFor("org.example.unknown"))
    }
}
