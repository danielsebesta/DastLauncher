package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverOverrideTest {
    @Test
    fun `a picked image that loads beats themed monochrome and packs`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.PickedImage,
            resolve(PerAppIconChoice.PickedImage(loads = true), pack, monochrome = true),
        )
    }

    @Test
    fun `a picked image that does not load falls through to the pack`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON),
            resolve(PerAppIconChoice.PickedImage(loads = false), pack, monochrome = true),
        )
    }

    @Test
    fun `a picked image that does not load uses monochrome when no pack covers the app`() {
        assertEquals(
            ResolvedIcon.PlatformMonochrome,
            resolve(PerAppIconChoice.PickedImage(loads = false), monochrome = true),
        )
    }

    @Test
    fun `a themed per-app drawable is skipped while the switch is off`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)
        val choice = PerAppIconChoice.PackDrawable(PACK_LOW, LOW_ICON, loads = true, themed = true)

        assertEquals(ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON), resolve(choice, pack, monochrome = false))
    }

    @Test
    fun `a per-app pack drawable that loads beats themed monochrome and priority`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)
        val choice = PerAppIconChoice.PackDrawable(PACK_LOW, LOW_ICON, loads = true)

        assertEquals(ResolvedIcon.PackDrawable(PACK_LOW, LOW_ICON), resolve(choice, pack, monochrome = true))
    }

    @Test
    fun `a per-app pack drawable that does not load falls through to the next specific icon`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)
        val choice = PerAppIconChoice.PackDrawable(PACK_LOW, LOW_ICON, loads = false)

        assertEquals(ResolvedIcon.PackDrawable(PACK_HIGH, HIGH_ICON), resolve(choice, pack, monochrome = false))
    }

    @Test
    fun `an app icon choice skips packs`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(ResolvedIcon.PlatformIcon, resolve(PerAppIconChoice.AppIcon, pack, monochrome = false))
    }

    @Test
    fun `an app icon choice still uses the platform monochrome layer`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to HIGH_ICON)

        assertEquals(
            ResolvedIcon.PlatformMonochrome,
            resolve(PerAppIconChoice.AppIcon, pack, monochrome = true),
        )
    }

    @Test
    fun `a per-app drawable is used even when that pack is outside the priority order`() {
        val choice = PerAppIconChoice.PackDrawable(PACK_OTHER, LOW_ICON, loads = true)

        assertEquals(ResolvedIcon.PackDrawable(PACK_OTHER, LOW_ICON), resolve(choice, monochrome = false))
    }

    private fun resolve(
        choice: PerAppIconChoice,
        vararg packs: IconPackCatalog,
        monochrome: Boolean,
    ): ResolvedIcon = IconResolver.resolve(
        IconResolveRequest(
            packageName = SAMPLE_PACKAGE,
            className = SAMPLE_CLASS,
            choice = choice,
            themedIcons = monochrome,
            apiLevel = IconResolver.MONOCHROME_API,
            platformHasMonochrome = monochrome,
            packs = packs.toList(),
            dayOfMonth = FIRST_DAY,
        ),
    )
}
