package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverFallbackTest {
    @Test
    fun `a per app icon choice keeps the themed platform icon`() {
        val request = IconResolveRequest(
            packageName = SAMPLE_PACKAGE,
            className = SAMPLE_CLASS,
            choice = PerAppIconChoice.AppIcon,
            themedIcons = true,
            apiLevel = IconResolver.MONOCHROME_API,
            platformHasMonochrome = true,
            dayOfMonth = FIRST_DAY,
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
