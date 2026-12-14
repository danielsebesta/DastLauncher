package dev.sebesta.dastlauncher.core.gestures

import org.junit.Assert.assertEquals
import org.junit.Test

class GestureBindingsTest {
    @Test
    fun `defaults match the section 2_1 table`() {
        val bindings = GestureBindings.Defaults
        assertEquals(GestureAction.OpenSearch, bindings.swipeUp)
        assertEquals(GestureAction.NotificationShade, bindings.swipeDown)
        assertEquals(GestureAction.Nothing, bindings.doubleTap)
        assertEquals(GestureAction.OpenHomeMenu, bindings.longPress)
        assertEquals(GestureAction.OpenAppSheet, bindings.rowSwipeTowardThumb)
        assertEquals(GestureAction.OpenAppSheet, bindings.rowSwipeTowardOther)
        assertEquals(GestureAction.OpenSearch, bindings.homeWhileHome)
    }

    @Test
    fun `two gestures may share an action and nothing is allowed`() {
        val bindings = GestureBindings.Defaults
            .with(ConfigurableGesture.SwipeDown, GestureAction.OpenSearch)
            .with(ConfigurableGesture.DoubleTap, GestureAction.Nothing)
        assertEquals(GestureAction.OpenSearch, bindings[ConfigurableGesture.SwipeUp])
        assertEquals(GestureAction.OpenSearch, bindings[ConfigurableGesture.SwipeDown])
        assertEquals(GestureAction.Nothing, bindings[ConfigurableGesture.DoubleTap])
    }
}
