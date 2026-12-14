package dev.sebesta.dastlauncher.feature.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsBackPreviewTest {
    @Test
    fun scaleStartsFullAndShrinksCalmly() {
        assertEquals(1f, settingsBackScale(0f, reducedMotion = false))
        assertEquals(0.92f, settingsBackScale(1f, reducedMotion = false), 0f)
        assertEquals(0.96f, settingsBackScale(0.5f, reducedMotion = false), 0f)
    }

    @Test
    fun alphaStartsOpaqueAndFadesSlightly() {
        assertEquals(1f, settingsBackAlpha(0f, reducedMotion = false))
        assertEquals(0.8f, settingsBackAlpha(1f, reducedMotion = false), 0f)
    }

    @Test
    fun reducedMotionKeepsThePageStillUntilCommit() {
        assertEquals(1f, settingsBackScale(0.7f, reducedMotion = true))
        assertEquals(1f, settingsBackAlpha(1f, reducedMotion = true))
    }

    @Test
    fun progressIsClamped() {
        assertEquals(0.92f, settingsBackScale(2f, reducedMotion = false), 0f)
        assertEquals(1f, settingsBackScale(-1f, reducedMotion = false), 0f)
    }
}
