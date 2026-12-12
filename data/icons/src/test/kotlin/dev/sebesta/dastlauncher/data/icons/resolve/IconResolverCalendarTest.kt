package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Test

class IconResolverCalendarTest {
    @Test
    fun `a valid series uses the day number without a leading zero`() {
        val listed = withCalendar(
            iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to STATIC_ICON),
            component(SAMPLE_PACKAGE, SAMPLE_CLASS),
            DAY_PREFIX,
        )
        val pack = listed.copy(drawableNames = listed.drawableNames + PADDED_DAY)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, DAY_PREFIX + FIRST_DAY),
            resolvePacks(pack, dayOfMonth = FIRST_DAY),
        )
        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, DAY_PREFIX + SECOND_DAY),
            resolvePacks(pack, dayOfMonth = SECOND_DAY),
        )
    }

    @Test
    fun `the last day of the month uses the 31 drawable`() {
        val pack = withCalendar(
            iconPack(PACK_HIGH),
            component(SAMPLE_PACKAGE, SAMPLE_CLASS),
            DAY_PREFIX,
        )

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, DAY_PREFIX + IconResolver.CALENDAR_DAY_COUNT),
            resolvePacks(pack, dayOfMonth = IconResolver.CALENDAR_DAY_COUNT),
        )
    }

    @Test
    fun `a missing day falls back to the static item`() {
        val pack = withCalendar(
            iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to STATIC_ICON),
            component(SAMPLE_PACKAGE, SAMPLE_CLASS),
            DAY_PREFIX,
            missingDays = setOf(MISSING_DAY),
        )

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, STATIC_ICON),
            resolvePacks(pack, dayOfMonth = MISSING_DAY),
        )
    }

    @Test
    fun `a series missing another day still uses today`() {
        val pack = withCalendar(
            iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to STATIC_ICON),
            component(SAMPLE_PACKAGE, SAMPLE_CLASS),
            DAY_PREFIX,
            missingDays = setOf(MISSING_DAY),
        )

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, DAY_PREFIX + FIRST_DAY),
            resolvePacks(pack, dayOfMonth = FIRST_DAY),
        )
    }

    @Test
    fun `a lower pack calendar series is used when a higher pack has no mapping`() {
        val high = iconPack(PACK_HIGH)
        val low = withCalendar(iconPack(PACK_LOW), component(SAMPLE_PACKAGE, SAMPLE_CLASS), DAY_PREFIX)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_LOW, DAY_PREFIX + FIRST_DAY),
            resolvePacks(high, low),
        )
    }

    @Test
    fun `the app series is used when no pack has a specific icon`() {
        val high = iconPack(PACK_HIGH)

        assertEquals(
            ResolvedIcon.AppCalendarDrawable(SAMPLE_PACKAGE, DAY_PREFIX + FIRST_DAY),
            resolvePacks(high, appCalendar = appSeries()),
        )
        assertEquals("com.teslacoilsw.launcher.calendarIconArray", AppCalendarSeries.METADATA_NAME)
    }

    @Test
    fun `a pack static item beats the app series`() {
        val pack = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to STATIC_ICON)

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, STATIC_ICON),
            resolvePacks(pack, appCalendar = appSeries()),
        )
    }

    @Test
    fun `a pack calendar series beats the app series`() {
        val pack = withCalendar(
            iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to STATIC_ICON),
            component(SAMPLE_PACKAGE, SAMPLE_CLASS),
            DAY_PREFIX,
        )

        assertEquals(
            ResolvedIcon.PackDrawable(PACK_HIGH, DAY_PREFIX + FIRST_DAY),
            resolvePacks(pack, appCalendar = appSeries()),
        )
    }

    @Test
    fun `an invalid app series falls back to the platform icon`() {
        assertEquals(
            ResolvedIcon.PlatformIcon,
            resolvePacks(appCalendar = appSeries(missingDays = setOf(MISSING_DAY)), dayOfMonth = MISSING_DAY),
        )
    }

    @Test
    fun `an invalid pack series with no static item uses the app series`() {
        val pack = withCalendar(
            iconPack(PACK_HIGH),
            component(SAMPLE_PACKAGE, SAMPLE_CLASS),
            DAY_PREFIX,
            missingDays = setOf(MISSING_DAY),
        )

        assertEquals(
            ResolvedIcon.AppCalendarDrawable(SAMPLE_PACKAGE, DAY_PREFIX + MISSING_DAY),
            resolvePacks(pack, appCalendar = appSeries(), dayOfMonth = MISSING_DAY),
        )
    }

    @Test
    fun `a pack that is not installed does not block the app series`() {
        val gone = iconPack(PACK_HIGH, component(SAMPLE_PACKAGE, SAMPLE_CLASS) to STATIC_ICON).copy(installed = false)

        assertEquals(
            ResolvedIcon.AppCalendarDrawable(SAMPLE_PACKAGE, DAY_PREFIX + FIRST_DAY),
            resolvePacks(gone, appCalendar = appSeries()),
        )
    }
}
