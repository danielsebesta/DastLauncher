package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HasRoomForIllustrationTest {
    @Test
    fun aPhoneHeldUprightHasRoom() {
        assertTrue(leavesRoomForText(windowHeight = 640.dp, fontScale = 1.3f))
    }

    @Test
    fun aPhoneOnItsSideHasNone() {
        assertFalse(leavesRoomForText(windowHeight = 360.dp, fontScale = 1f))
    }

    @Test
    fun largeTextNeedsTheRoomItself() {
        assertFalse(leavesRoomForText(windowHeight = 780.dp, fontScale = 2f))
    }
}
