package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Boundary tests for [AndroidCapabilities.from]. Every threshold is checked
 * from both sides so an off-by-one in the model fails loudly.
 */
public class AndroidCapabilitiesTest {

    private fun caps(
        sdkInt: Int,
        smallestWidthDp: Int = 411,
        targetSdkInt: Int = AndroidCapabilities.DEFAULT_TARGET_SDK,
    ): AndroidCapabilities = AndroidCapabilities.from(
        sdkInt = sdkInt,
        smallestWidthDp = smallestWidthDp,
        targetSdkInt = targetSdkInt,
    )

    @Test
    public fun `min sdk boundary 28 below 29 at`() {
        assertFalse(caps(sdkInt = 28).isAtOrAboveMinSdk)
        assertTrue(caps(sdkInt = 29).isAtOrAboveMinSdk)
    }

    @Test
    public fun `conversation bubbles start at 30 not 29`() {
        assertFalse(caps(sdkInt = 29).supportsConversationBubbles)
        assertTrue(caps(sdkInt = 30).supportsConversationBubbles)
    }

    @Test
    public fun `remote views api31 additions start at 31 not 30`() {
        assertFalse(caps(sdkInt = 30).supportsRemoteViewsApi31Additions)
        assertTrue(caps(sdkInt = 31).supportsRemoteViewsApi31Additions)
    }

    @Test
    public fun `themed icon monochrome layer starts at 33 not 32`() {
        assertFalse(caps(sdkInt = 32).supportsThemedIconMonochromeLayer)
        assertTrue(caps(sdkInt = 33).supportsThemedIconMonochromeLayer)
    }

    @Test
    public fun `predictive back progress starts at 34 not 33`() {
        assertFalse(caps(sdkInt = 33).supportsPredictiveBackProgress)
        assertTrue(caps(sdkInt = 34).supportsPredictiveBackProgress)
    }

    @Test
    public fun `sdk 35 edge to edge and 16kb platform but no live updates or app functions`() {
        val at35 = caps(sdkInt = 35)
        assertTrue(at35.edgeToEdgeEnforced)
        assertTrue(at35.platformSupports16KbPageSizeDevices)
        assertFalse(at35.supportsLiveUpdates)
        assertFalse(at35.supportsAppFunctions)
        assertFalse(at35.supportsMetricStyle)
        assertFalse(at35.automaticThemedIconsPossible)
        assertFalse(at35.predictiveBackEnabledByDefault)
    }

    @Test
    public fun `sdk 36 live updates app functions auto themed possible but no metric style`() {
        val at36 = caps(sdkInt = 36)
        assertTrue(at36.supportsLiveUpdates)
        assertTrue(at36.supportsAppFunctions)
        assertTrue(at36.automaticThemedIconsPossible)
        assertTrue(at36.predictiveBackEnabledByDefault)
        assertFalse(at36.supportsMetricStyle)
    }

    @Test
    public fun `sdk 37 metric style arrives`() {
        assertFalse(caps(sdkInt = 36).supportsMetricStyle)
        assertTrue(caps(sdkInt = 37).supportsMetricStyle)
    }

    @Test
    public fun `edge to edge opt out only effective on sdk 35`() {
        assertTrue(caps(sdkInt = 35).edgeToEdgeOptOutEffective)
        assertFalse(caps(sdkInt = 36).edgeToEdgeOptOutEffective)
        assertFalse(caps(sdkInt = 37).edgeToEdgeOptOutEffective)
        // Not enforced at all below 35, so there is nothing to opt out of.
        assertFalse(caps(sdkInt = 34).edgeToEdgeEnforced)
        assertFalse(caps(sdkInt = 34).edgeToEdgeOptOutEffective)
    }

    @Test
    public fun `edge to edge enforcement also needs target 35`() {
        assertFalse(caps(sdkInt = 37, targetSdkInt = 34).edgeToEdgeEnforced)
        assertTrue(caps(sdkInt = 37, targetSdkInt = 35).edgeToEdgeEnforced)
    }

    @Test
    public fun `predictive back default needs device and target 36`() {
        assertFalse(caps(sdkInt = 35, targetSdkInt = 37).predictiveBackEnabledByDefault)
        assertFalse(caps(sdkInt = 36, targetSdkInt = 35).predictiveBackEnabledByDefault)
        assertTrue(caps(sdkInt = 36, targetSdkInt = 36).predictiveBackEnabledByDefault)
        assertTrue(caps(sdkInt = 37, targetSdkInt = 37).predictiveBackEnabledByDefault)
    }

    @Test
    public fun `large screen boundary 599 below 600 at`() {
        assertFalse(caps(sdkInt = 37, smallestWidthDp = 599).isLargeScreen)
        assertTrue(caps(sdkInt = 37, smallestWidthDp = 600).isLargeScreen)
    }

    @Test
    public fun `orientation restrictions ignored only on large screen sdk36 target36 plus`() {
        // Phone width: never ignored, even on the newest SDK/target.
        assertFalse(
            caps(sdkInt = 37, smallestWidthDp = 599)
                .orientationRestrictionsIgnoredOnLargeScreen,
        )
        // Large screen but old device or old target: restrictions still apply.
        assertFalse(
            caps(sdkInt = 35, smallestWidthDp = 600)
                .orientationRestrictionsIgnoredOnLargeScreen,
        )
        assertFalse(
            caps(sdkInt = 36, smallestWidthDp = 600, targetSdkInt = 35)
                .orientationRestrictionsIgnoredOnLargeScreen,
        )
        assertTrue(
            caps(sdkInt = 36, smallestWidthDp = 600, targetSdkInt = 36)
                .orientationRestrictionsIgnoredOnLargeScreen,
        )
        assertTrue(
            caps(sdkInt = 37, smallestWidthDp = 600, targetSdkInt = 37)
                .orientationRestrictionsIgnoredOnLargeScreen,
        )
    }

    @Test
    public fun `resizability opt out exists for target 36 and is gone for target 37`() {
        assertTrue(
            caps(sdkInt = 36, smallestWidthDp = 600, targetSdkInt = 36)
                .largeScreenResizabilityOptOutAvailable,
        )
        assertFalse(
            caps(sdkInt = 37, smallestWidthDp = 600, targetSdkInt = 37)
                .largeScreenResizabilityOptOutAvailable,
        )
        assertFalse(
            caps(sdkInt = 36, smallestWidthDp = 599, targetSdkInt = 36)
                .largeScreenResizabilityOptOutAvailable,
        )
    }

    @Test
    public fun `inputs are echoed and default target is 37`() {
        val caps = AndroidCapabilities.from(sdkInt = 36, smallestWidthDp = 600)
        assertEquals(36, caps.sdkInt)
        assertEquals(600, caps.smallestWidthDp)
        assertEquals(37, caps.targetSdkInt)
        assertEquals(37, AndroidCapabilities.DEFAULT_TARGET_SDK)
        assertEquals(29, AndroidCapabilities.MIN_SDK)
        assertEquals(600, AndroidCapabilities.LARGE_SCREEN_SMALLEST_WIDTH_DP)
    }

    @Test
    public fun `same inputs give equal capabilities`() {
        assertEquals(
            caps(sdkInt = 36, smallestWidthDp = 600),
            caps(sdkInt = 36, smallestWidthDp = 600),
        )
    }

    @Test
    public fun `negative inputs are rejected`() {
        assertThrowsIllegalArgument { AndroidCapabilities.from(sdkInt = -1, smallestWidthDp = 411) }
        assertThrowsIllegalArgument { AndroidCapabilities.from(sdkInt = 37, smallestWidthDp = -1) }
        assertThrowsIllegalArgument {
            AndroidCapabilities.from(sdkInt = 37, smallestWidthDp = 411, targetSdkInt = -1)
        }
    }

    private fun assertThrowsIllegalArgument(block: () -> Unit) {
        try {
            block()
        } catch (expected: IllegalArgumentException) {
            return
        }
        fail("Expected IllegalArgumentException")
    }
}
