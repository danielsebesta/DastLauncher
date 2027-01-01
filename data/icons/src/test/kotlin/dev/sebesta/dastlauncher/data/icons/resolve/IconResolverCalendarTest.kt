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
}
