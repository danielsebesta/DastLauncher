package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverUnknownAppTest {
    @Test
    fun `unknown app uses the supplied label monogram`() {
        val request = baseRequest().copy(unknownAppMonogram = "WA")
        assertEquals(
            ResolvedIcon.BundledMonogram("WA", IconGlyphTintRole.Primary),
            IconResolver.resolve(request),
        )
    }

    @Test
    fun `ring mode draws an empty ring monogram`() {
        val request = baseRequest().copy(unknownAppIconFallback = UnknownAppIconFallback.Ring)
        assertEquals(
            ResolvedIcon.BundledMonogram("", IconGlyphTintRole.Primary, ring = true),
            IconResolver.resolve(request),
        )
    }

    private fun baseRequest() = IconResolveRequest(
        packageName = "com.example.app",
        className = "Main",
        apiLevel = IconResolver.MONOCHROME_API,
        dayOfMonth = 1,
        materialSymbolsDefault = true,
        unknownAppMonogram = "?",
    )
}
