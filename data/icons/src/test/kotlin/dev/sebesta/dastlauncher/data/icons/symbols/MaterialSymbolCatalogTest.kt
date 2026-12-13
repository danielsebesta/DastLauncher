package dev.sebesta.dastlauncher.data.icons.symbols

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MaterialSymbolCatalogTest {
    @Test
    fun `every catalog name has a matching codepoint`() {
        MaterialSymbolCatalog.all().forEach { entry ->
            assertEquals(entry.codepoint, MaterialSymbolCatalog.codepointOf(entry.name))
            assertNotNull(entry.labelRes)
        }
    }

    @Test
    fun `unknown names are absent`() {
        assertEquals(null, MaterialSymbolCatalog.codepointOf("not_a_symbol"))
    }
}
