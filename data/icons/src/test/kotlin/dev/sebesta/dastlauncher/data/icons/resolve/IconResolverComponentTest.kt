package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverComponentTest {
    @Test
    fun `a class that starts with a dot is completed with the package name`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, RELATIVE_CLASS) to HIGH_ICON)

        assertEquals(ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON), resolvePacks(pack))
    }

    @Test
    fun `clock tokens are ignored on a component`() {
        val outside = iconPack(PACK_HIGH, "ComponentInfo{$SAMPLE_PACKAGE/$SAMPLE_CLASS}:CLOCK" to HIGH_ICON)
        val inside = iconPack(PACK_LOW, "ComponentInfo{$SAMPLE_PACKAGE/$SAMPLE_CLASS:CLOCK}" to LOW_ICON)

        assertEquals(ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON), resolvePacks(outside))
        assertEquals(ResolvedIcon.PackDrawable(PACK_LOW, LOW_ICON), resolvePacks(inside))
    }

    @Test
    fun `an exact class match wins when the package maps several drawables`() {
        val pack = iconPack(
            PACK_HIGH,
            component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON,
            component(SAMPLE_PACKAGE, OTHER_CLASS) to LOW_ICON,
        )

        assertEquals(ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON), resolvePacks(pack))
        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, LOW_ICON),
            resolvePacks(pack, className = OTHER_CLASS),
        )
    }

    @Test
    fun `an activity the pack did not list stays unmatched`() {
        val pack = iconPack(
            PACK_HIGH,
            component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON,
            component(SAMPLE_PACKAGE, OTHER_CLASS) to HIGH_ICON,
        )

        assertEquals(ResolvedIcon.PlatformIcon, resolvePacks(pack, className = UNLISTED_CLASS))
    }

    @Test
    fun `different drawables are not reused for an unlisted activity`() {
        val pack = iconPack(
            PACK_HIGH,
            component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON,
            component(SAMPLE_PACKAGE, OTHER_CLASS) to LOW_ICON,
        )

        assertEquals(ResolvedIcon.PlatformIcon, resolvePacks(pack, className = UNLISTED_CLASS))
    }

    @Test
    fun `a calendar series is not reused for a sibling activity`() {
        val pack = withCalendar(iconPack(PACK_HIGH), component(SAMPLE_PACKAGE, SAMPLE_CLASS), DAY_PREFIX)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, DAY_PREFIX + FIRST_DAY),
            resolvePacks(pack),
        )
        assertEquals(ResolvedIcon.PlatformIcon, resolvePacks(pack, className = OTHER_CLASS))
    }

    @Test
    fun `a malformed component is ignored and the other pack still resolves`() {
        val broken = IconPackCatalog(
            packageName = PACK_HIGH,
            items = listOf(IconPackCatalog.Item("not a component", HIGH_ICON)),
            drawableNames = setOf(HIGH_ICON),
        )
        val low = iconPack(PACK_LOW, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to LOW_ICON)

        assertEquals(ResolvedIcon.PackDrawable(PACK_LOW, LOW_ICON), resolvePacks(broken, low))
    }

    @Test
    fun `an unlisted activity uses the app series instead of a sibling drawable`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, OTHER_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.AppCalendarDrawable(SAMPLE_PACKAGE, DAY_PREFIX + FIRST_DAY),
            resolvePacks(pack, className = SAMPLE_CLASS, appCalendar = appSeries()),
        )
    }
}
