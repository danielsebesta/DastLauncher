package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverFallbackTest {
    @Test
    fun `global symbol follows pack and precedes platform`() {
        val request = IconResolveRequest(
            packageName = SAMPLE_PACKAGE,
            className = SAMPLE_CLASS,
            apiLevel = API_29,
            dayOfMonth = FIRST_DAY,
            applicationCategory = android.content.pm.ApplicationInfo.CATEGORY_GAME,
            materialSymbolsDefault = true,
        )
        assertEquals("sports_esports", (IconResolver.resolve(request) as ResolvedIcon.BundledSymbol).symbolName)
        assertEquals(
            ResolvedIcon.PlatformIcon,
            IconResolver.resolve(request.copy(materialSymbolsDefault = false)),
        )
    }

    @Test
    fun `an applicable installed pack wins over global symbols`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)
        val request = IconResolveRequest(
            packageName = SAMPLE_PACKAGE,
            className = SAMPLE_CLASS,
            apiLevel = API_29,
            packs = listOf(pack),
            dayOfMonth = FIRST_DAY,
            applicationCategory = android.content.pm.ApplicationInfo.CATEGORY_GAME,
            materialSymbolsDefault = true,
        )
        assertEquals(ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON), IconResolver.resolve(request))
    }

    @Test
    fun `unmapped global symbol uses a bundled monogram even while themed icons are on`() {
        val request = IconResolveRequest(
            packageName = "org.example.unknown",
            className = SAMPLE_CLASS,
            themedIcons = true,
            apiLevel = IconResolver.MONOCHROME_API,
            platformHasMonochrome = true,
            dayOfMonth = FIRST_DAY,
            materialSymbolsDefault = true,
            unknownAppIconFallback = UnknownAppIconFallback.Monogram,
            unknownAppMonogram = "UN",
        )
        assertEquals(
            ResolvedIcon.BundledMonogram(
                "UN",
                dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole.Primary,
            ),
            IconResolver.resolve(request),
        )
    }

    @Test
    fun `per app icon choice beats global symbol and themed platform choice`() {
        val request = IconResolveRequest(
            packageName = SAMPLE_PACKAGE,
            className = SAMPLE_CLASS,
            choice = PerAppIconChoice.AppIcon,
            themedIcons = true,
            apiLevel = IconResolver.MONOCHROME_API,
            platformHasMonochrome = true,
            dayOfMonth = FIRST_DAY,
            applicationCategory = android.content.pm.ApplicationInfo.CATEGORY_GAME,
            materialSymbolsDefault = true,
        )
        assertEquals(ResolvedIcon.PlatformMonochrome, IconResolver.resolve(request))
    }

    @Test
    fun `a missing specific drawable is skipped for the next pack`() {
        val high = IconPackCatalog(
            packageName = PACK_HIGH,
            items = listOf(IconPackCatalog.Item(component(SAMPLE_PACKAGE, SAMPLE_CLASS), GONE_DRAWABLE)),
        )
        val low = iconPack(PACK_LOW, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to LOW_ICON)

        assertEquals(ResolvedIcon.PackDrawable(PACK_LOW, LOW_ICON), resolvePacks(high, low))
    }

    @Test
    fun `a missing static drawable does not hide the app calendar series`() {
        val high = IconPackCatalog(
            packageName = PACK_HIGH,
            items = listOf(IconPackCatalog.Item(component(SAMPLE_PACKAGE, SAMPLE_CLASS), GONE_DRAWABLE)),
        )

        assertEquals(
            ResolvedIcon.AppCalendarDrawable(SAMPLE_PACKAGE, DAY_PREFIX + FIRST_DAY),
            resolvePacks(high, appCalendar = appSeries()),
        )
    }
}
