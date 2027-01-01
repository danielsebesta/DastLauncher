package dev.sebesta.dastlauncher.core.designsystem.haptics

import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DastHapticsTest {
    @Test
    fun everyPatternHasItsOwnPlatformType() {
        val types = DastHaptic.entries.map { it.toFeedbackType() }
        assertEquals(DastHaptic.entries.size, types.toSet().size)
        assertEquals(HapticFeedbackType.GestureThresholdActivate, DastHaptic.GestureThreshold.toFeedbackType())
        assertEquals(HapticFeedbackType.LongPress, DastHaptic.LongPress.toFeedbackType())
        assertEquals(HapticFeedbackType.SegmentTick, DastHaptic.Snap.toFeedbackType())
        assertEquals(HapticFeedbackType.SegmentFrequentTick, DastHaptic.Breath.toFeedbackType())
        assertEquals(HapticFeedbackType.Confirm, DastHaptic.Success.toFeedbackType())
        assertEquals(HapticFeedbackType.Reject, DastHaptic.Error.toFeedbackType())
    }

    @Test
    fun disabledHapticsPlayNothing() {
        val played = mutableListOf<HapticFeedbackType>()
        val haptics = dastHaptics(enabled = false) { played += it }
        DastHaptic.entries.forEach(haptics::perform)
        assertTrue(played.isEmpty())
    }

    @Test
    fun enabledHapticsPlayTheMappedType() {
        val played = mutableListOf<HapticFeedbackType>()
        val haptics = dastHaptics(enabled = true) { played += it }
        haptics.perform(DastHaptic.Snap)
        assertEquals(listOf(HapticFeedbackType.SegmentTick), played)
    }
}
