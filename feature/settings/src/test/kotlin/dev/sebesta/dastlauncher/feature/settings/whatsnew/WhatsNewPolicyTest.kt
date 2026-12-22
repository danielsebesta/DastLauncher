package dev.sebesta.dastlauncher.feature.settings.whatsnew

import org.junit.Assert.assertEquals
import org.junit.Test

class WhatsNewPolicyTest {
    private val versions = listOf(5, 6, 8)

    @Test
    fun aVersionThatWasSeenIsNotShownAgain() {
        assertEquals(emptyList<Int>(), WhatsNewPolicy.unread(lastSeen = 8, current = 8, versions))
    }

    @Test
    fun theNextVersionIsShown() {
        assertEquals(listOf(6), WhatsNewPolicy.unread(lastSeen = 5, current = 6, versions))
    }

    @Test
    fun skippedVersionsAreShownNewestFirst() {
        assertEquals(listOf(8, 6), WhatsNewPolicy.unread(lastSeen = 5, current = 8, versions))
    }

    @Test
    fun anExistingUserWithoutARecordSeesOnlyTheCurrentVersion() {
        assertEquals(listOf(6), WhatsNewPolicy.unread(lastSeen = null, current = 6, versions))
        assertEquals(emptyList<Int>(), WhatsNewPolicy.unread(lastSeen = null, current = 7, versions))
    }

    @Test
    fun aVersionWithoutNotesShowsNothing() {
        assertEquals(emptyList<Int>(), WhatsNewPolicy.unread(lastSeen = 6, current = 7, versions))
    }

    @Test
    fun aDowngradeShowsNothing() {
        assertEquals(emptyList<Int>(), WhatsNewPolicy.unread(lastSeen = 8, current = 6, versions))
    }
}
