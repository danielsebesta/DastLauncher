package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverPriorityTest {
    @Test
    fun `an empty pack list uses the platform icon`() {
        assertEquals(ResolvedIcon.PlatformIcon, resolvePacks())
    }

    @Test
    fun `the higher pack wins when both packs have a specific icon`() {
        val high = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)
        val low = iconPack(PACK_LOW, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to LOW_ICON)

        assertEquals(ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON), resolvePacks(high, low))
    }

    @Test
    fun `a lower pack supplies the specific icon the higher pack lacks`() {
        val high = iconPack(PACK_HIGH, component(OTHER_PACKAGE, OTHER_PACKAGE_CLASS) to HIGH_ICON)
        val low = iconPack(PACK_LOW, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to LOW_ICON)

        assertEquals(ResolvedIcon.PackDrawable(PACK_LOW, LOW_ICON), resolvePacks(high, low))
    }

    @Test
    fun `the platform icon is used when no specific icon exists`() {
        val high = iconPack(PACK_HIGH, component(OTHER_PACKAGE, OTHER_PACKAGE_CLASS) to HIGH_ICON)

        assertEquals(ResolvedIcon.PlatformIcon, resolvePacks(high))
    }

    @Test
    fun `a pack that is not installed is skipped`() {
        val gone = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON).copy(installed = false)
        val low = iconPack(PACK_LOW, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to LOW_ICON)

        assertEquals(ResolvedIcon.PackDrawable(PACK_LOW, LOW_ICON), resolvePacks(gone, low))
    }

    @Test
    fun `a pack that cannot be read is skipped`() {
        val broken = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON).copy(readable = false)
        val low = iconPack(PACK_LOW, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to LOW_ICON)

        assertEquals(ResolvedIcon.PackDrawable(PACK_LOW, LOW_ICON), resolvePacks(broken, low))
    }
}
