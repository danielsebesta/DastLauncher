package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverThemedTest {
    @Test
    fun `themed icons off keeps the pack drawable when a monochrome layer exists`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON),
            resolve(pack, themedIcons = false, apiLevel = IconResolver.MONOCHROME_API, platformHasMonochrome = true),
        )
    }

    @Test
    fun `themed icons on api 33 keep an ordinary pack drawable ahead of the monochrome layer`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON),
            resolve(pack, themedIcons = true, apiLevel = IconResolver.MONOCHROME_API, platformHasMonochrome = true),
        )
    }

    @Test
    fun `themed icons on api 33 use the monochrome layer when no pack covers the app`() {
        assertEquals(
            ResolvedIcon.PlatformMonochrome,
            resolve(themedIcons = true, apiLevel = IconResolver.MONOCHROME_API, platformHasMonochrome = true),
        )
    }

    @Test
    fun `a themed pack is skipped while the switch is off`() {
        val themed = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON).copy(themed = true)
        val ordinary = iconPack(PACK_LOW, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to LOW_ICON)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_LOW, LOW_ICON),
            resolve(
                themed,
                ordinary,
                themedIcons = false,
                apiLevel = IconResolver.MONOCHROME_API,
                platformHasMonochrome = true,
            ),
        )
    }

    @Test
    fun `a themed pack is used and marked for tint while the switch is on`() {
        val themed = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON).copy(themed = true)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON, themed = true),
            resolve(themed, themedIcons = true, apiLevel = IconResolver.MONOCHROME_API, platformHasMonochrome = true),
        )
    }

    @Test
    fun `themed icons on api 33 keep a pack drawable when the platform icon has no monochrome layer`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON),
            resolve(pack, themedIcons = true, apiLevel = IconResolver.MONOCHROME_API, platformHasMonochrome = false),
        )
    }

    @Test
    fun `themed icons on api 33 keep the platform icon when no monochrome layer exists`() {
        assertEquals(
            ResolvedIcon.PlatformIcon,
            resolve(themedIcons = true, apiLevel = IconResolver.MONOCHROME_API, platformHasMonochrome = false),
        )
    }

    @Test
    fun `themed icons below the monochrome api do not invent a glyph`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON),
            resolve(pack, themedIcons = true, apiLevel = API_BEFORE_MONOCHROME, platformHasMonochrome = true),
        )
    }

    @Test
    fun `themed icons on api 29 keep the platform icon when no pack covers the app`() {
        assertEquals(
            ResolvedIcon.PlatformIcon,
            resolve(themedIcons = true, apiLevel = API_29, platformHasMonochrome = false),
        )
    }

    @Test
    fun `themed icons on api 29 keep the pack drawable in its own colours`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON),
            resolve(pack, themedIcons = true, apiLevel = API_29, platformHasMonochrome = false),
        )
    }

    @Test
    fun `a pack calendar series beats the platform monochrome layer`() {
        val pack = withCalendar(iconPack(PACK_HIGH), component(SAMPLE_PACKAGE, SAMPLE_CLASS), DAY_PREFIX)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, DAY_PREFIX + FIRST_DAY),
            resolve(
                pack,
                themedIcons = true,
                apiLevel = IconResolver.MONOCHROME_API,
                platformHasMonochrome = true,
                appCalendar = appSeries(),
            ),
        )
    }

    private fun resolve(
        vararg packs: IconPackCatalog,
        themedIcons: Boolean,
        apiLevel: Int,
        platformHasMonochrome: Boolean,
        appCalendar: AppCalendarSeries? = null,
    ): ResolvedIcon = IconResolver.resolve(
        IconResolveRequest(
            packageName = SAMPLE_PACKAGE,
            className = SAMPLE_CLASS,
            themedIcons = themedIcons,
            apiLevel = apiLevel,
            platformHasMonochrome = platformHasMonochrome,
            packs = packs.toList(),
            appCalendar = appCalendar,
            dayOfMonth = FIRST_DAY,
        ),
    )
}
