package dev.sebesta.dastlauncher.core.ui.firstframe

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FirstFrameReadyWhenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val activity = Robolectric.buildActivity(GateActivity::class.java).get()
    private val gate = activity.firstFrameGate

    @Test
    fun aGateNothingHoldsStaysClosedSoTheTimeLimitDecides() {
        assertFalse(gate.isOpen)
    }

    @Test
    fun theGateOpensOnlyOnceEveryPartIsReady() {
        var home by mutableStateOf(false)
        var cards by mutableStateOf(false)
        composeRule.setContent {
            CompositionLocalProvider(LocalActivity provides activity) {
                FirstFrameReadyWhen(home)
                FirstFrameReadyWhen(cards)
            }
        }
        composeRule.waitForIdle()
        assertFalse(gate.isOpen)

        home = true
        composeRule.waitForIdle()
        assertFalse(gate.isOpen)

        cards = true
        composeRule.waitForIdle()
        assertTrue(gate.isOpen)
    }

    @Test
    fun onceOpenTheGateStaysOpenWhenAPartIsAddedLater() {
        var later by mutableStateOf(false)
        composeRule.setContent {
            CompositionLocalProvider(LocalActivity provides activity) {
                FirstFrameReadyWhen(true)
                if (later) FirstFrameReadyWhen(false)
            }
        }
        composeRule.waitForIdle()
        assertTrue(gate.isOpen)

        later = true
        composeRule.waitForIdle()
        assertTrue(gate.isOpen)
    }

    @Test
    fun aPartThatLeavesBeforeItIsReadyNoLongerHoldsTheGate() {
        var shown by mutableStateOf(true)
        composeRule.setContent {
            CompositionLocalProvider(LocalActivity provides activity) {
                FirstFrameReadyWhen(true)
                if (shown) FirstFrameReadyWhen(false)
            }
        }
        composeRule.waitForIdle()
        assertFalse(gate.isOpen)

        shown = false
        composeRule.waitForIdle()
        assertTrue(gate.isOpen)
    }

    @Test
    fun outsideAnActivityWithAGateAPartDoesNothing() {
        composeRule.setContent { FirstFrameReadyWhen(false) }
        composeRule.waitForIdle()
    }
}

internal class GateActivity :
    ComponentActivity(),
    FirstFrameGateOwner {
    override val firstFrameGate = FirstFrameGate()
}
