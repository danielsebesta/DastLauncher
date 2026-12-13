package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IconResolverBundledTest {
    @Test
    fun `a bundled symbol beats packs`() {
        val choice = PerAppIconChoice.BundledSymbol("home", IconGlyphTintRole.Primary)
        val resolved = resolve(choice)
        assertTrue(resolved is ResolvedIcon.BundledSymbol)
        val symbol = resolved as ResolvedIcon.BundledSymbol
        assertEquals("home", symbol.symbolName)
        assertEquals(MaterialSymbolCatalog.codepointOf("home"), symbol.codepoint)
    }

    @Test
    fun `an invalid symbol name is ignored`() {
        assertEquals(
            ResolvedIcon.PlatformIcon,
            resolve(PerAppIconChoice.BundledSymbol("missing_symbol")),
        )
    }

    private fun resolve(choice: PerAppIconChoice): ResolvedIcon = IconResolver.resolve(
        IconResolveRequest(
            packageName = SAMPLE_PACKAGE,
            className = SAMPLE_CLASS,
            choice = choice,
            apiLevel = 36,
            dayOfMonth = 1,
        ),
    )
}
