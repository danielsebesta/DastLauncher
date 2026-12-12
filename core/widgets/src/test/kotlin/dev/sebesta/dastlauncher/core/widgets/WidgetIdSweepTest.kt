package dev.sebesta.dastlauncher.core.widgets

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetIdSweepTest {
    @Test
    fun orphanIdsAreHostIdsWithNoCommittedOrActivePendingRow() {
        val orphans = WidgetIdSweep.orphanIds(
            hostIds = setOf(PLACED_ID, ACTIVE_PENDING_ID, ABANDONED_PENDING_ID, UNKNOWN_HOST_ID),
            persistedIds = setOf(PLACED_ID),
            activePendingConfigIds = setOf(ACTIVE_PENDING_ID),
        )

        assertEquals(setOf(ABANDONED_PENDING_ID, UNKNOWN_HOST_ID), orphans)
        assertEquals(
            emptySet<Int>(),
            WidgetIdSweep.orphanIds(emptySet(), setOf(PLACED_ID), emptySet()),
        )
    }
}
