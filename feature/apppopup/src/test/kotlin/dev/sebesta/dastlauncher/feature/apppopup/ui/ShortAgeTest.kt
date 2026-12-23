package dev.sebesta.dastlauncher.feature.apppopup.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
class ShortAgeTest {
    @Test
    fun theLargestWholeUnitIsShown() {
        assertNull(age(minutes = 0))
        assertEquals("2m", age(minutes = 2))
        assertEquals("59m", age(minutes = 59))
        assertEquals("1h", age(minutes = 119))
        assertEquals("3d", age(minutes = 3 * 24 * 60 + 5))
    }

    @Test
    fun theUnitFollowsTheLanguage() {
        assertEquals("2\u00a0h", age(minutes = 120, locale = Locale.forLanguageTag("cs"))?.replace(' ', '\u00a0'))
    }

    private fun age(minutes: Long, locale: Locale = Locale.US) =
        shortAge(postedAtMillis = 0, nowMillis = minutes * 60_000, locale = locale)
}
