package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.feature.settings.ui.summaryBlockedBannerShown
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryBlockedBannerTest {
    @Test
    fun aRefusalOrABlockedScheduleShowsTheBanner() {
        assertTrue(summaryBlockedBannerShown(refused = true, scheduleOn = false, granted = false, dismissed = false))
        assertTrue(summaryBlockedBannerShown(refused = false, scheduleOn = true, granted = false, dismissed = false))
    }

    @Test
    fun dismissingHidesTheBannerEvenWhileTheScheduleStaysOn() {
        assertFalse(summaryBlockedBannerShown(refused = false, scheduleOn = true, granted = false, dismissed = true))
    }

    @Test
    fun accessGrantedLaterHidesTheBannerOfAnEarlierRefusal() {
        assertFalse(summaryBlockedBannerShown(refused = true, scheduleOn = true, granted = true, dismissed = false))
    }
}
