package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverUnknownAppTest {
    @Test
    fun `unknown app uses the supplied label monogram`() {
        val request = baseRequest().copy(
            unknownAppIconFallback = UnknownAppIconFallback.Monogram,
            unknownAppMonogram = "WA",
        )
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

    @Test
    fun `the default is the app's own icon`() {
        assertEquals(UnknownAppIconFallback.AppIcon, baseRequest().unknownAppIconFallback)
        assertEquals(ResolvedIcon.PlatformIcon, IconResolver.resolve(baseRequest()))
    }

    @Test
    fun `the app's own icon mode leaves an unmapped app to the platform icon`() {
        val request = baseRequest().copy(unknownAppIconFallback = UnknownAppIconFallback.AppIcon)
        assertEquals(ResolvedIcon.PlatformIcon, IconResolver.resolve(request))
    }

    @Test
    fun `the app's own icon mode still shows its monochrome layer when themed`() {
        val request = baseRequest().copy(
            unknownAppIconFallback = UnknownAppIconFallback.AppIcon,
            themedIcons = true,
            platformHasMonochrome = true,
        )
        assertEquals(ResolvedIcon.PlatformMonochrome, IconResolver.resolve(request))
    }

    @Test
    fun `the app's own icon mode does not replace a mapped glyph`() {
        val request = baseRequest().copy(
            unknownAppIconFallback = UnknownAppIconFallback.AppIcon,
            intentSymbol = "phone",
        )
        assertEquals(true, IconResolver.resolve(request) is ResolvedIcon.BundledSymbol)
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
