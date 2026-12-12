package dev.sebesta.dastlauncher.core.gestures

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchLockOutTest {
    @Test
    fun `all bindings may be nothing when the glance search button is on`() {
        val repair = SearchLockOut.repair(GestureBindings.AllNothing, glanceSearchButtonOn = true)
        assertFalse(repair.repaired)
        assertTrue(repair.glanceSearchButtonOn)
        assertTrue(SearchLockOut.isSearchReachable(repair.bindings, repair.glanceSearchButtonOn))
    }

    @Test
    fun `repair turns the glance search button on when every binding is nothing`() {
        val repair = SearchLockOut.repair(GestureBindings.AllNothing, glanceSearchButtonOn = false)
        assertTrue(repair.repaired)
        assertTrue(repair.glanceSearchButtonOn)
        assertEquals(GestureBindings.AllNothing, repair.bindings)
        assertTrue(SearchLockOut.isSearchReachable(repair.bindings, repair.glanceSearchButtonOn))
    }

    @Test
    fun `rebinding the last open-search gesture is refused when the glance button is off`() {
        val current = GestureBindings.AllNothing.with(ConfigurableGesture.SwipeUp, GestureAction.OpenSearch)
        val decision = SearchLockOut.decideRebind(
            current = current,
            gesture = ConfigurableGesture.SwipeUp,
            newAction = GestureAction.Nothing,
            glanceSearchButtonOn = false,
        )
        assertEquals(RebindDecision.Refused, decision)
    }

    @Test
    fun `rebinding open search is allowed when another search route remains`() {
        val current = GestureBindings.Defaults
        val decision = SearchLockOut.decideRebind(
            current = current,
            gesture = ConfigurableGesture.SwipeUp,
            newAction = GestureAction.Nothing,
            glanceSearchButtonOn = true,
        )
        assertTrue(decision is RebindDecision.Allowed)
        val allowed = decision as RebindDecision.Allowed
        assertEquals(GestureAction.Nothing, allowed.bindings.swipeUp)
        assertTrue(SearchLockOut.isSearchReachable(allowed.bindings, glanceSearchButtonOn = true))
    }

    @Test
    fun `settings stay reachable with every binding set to nothing`() {
        // Settings have four non-gesture routes; the binding map never guards them.
        assertEquals(GestureAction.Nothing, GestureBindings.AllNothing.homeWhileHome)
        assertEquals(GestureAction.Nothing, GestureBindings.AllNothing.longPress)
        val repair = SearchLockOut.repair(GestureBindings.AllNothing, glanceSearchButtonOn = false)
        assertTrue(repair.glanceSearchButtonOn)
    }

    @Test
    fun `a row swipe that opens search counts as a way in`() {
        val current = GestureBindings.AllNothing.with(
            ConfigurableGesture.RowSwipeTowardThumb,
            GestureAction.OpenSearch,
        )
        val decision = SearchLockOut.decideRebind(
            current = current,
            gesture = ConfigurableGesture.SwipeUp,
            newAction = GestureAction.Nothing,
            glanceSearchButtonOn = false,
        )
        assertTrue(decision is RebindDecision.Allowed)
        assertFalse(
            SearchLockOut.decideRebind(
                current = current,
                gesture = ConfigurableGesture.RowSwipeTowardThumb,
                newAction = GestureAction.Nothing,
                glanceSearchButtonOn = false,
            ) is RebindDecision.Allowed,
        )
    }

    @Test
    fun `turning the glance search button off is refused when no binding opens search`() {
        assertFalse(SearchLockOut.glanceSearchButtonAllowed(GestureBindings.AllNothing, enabled = false))
        assertTrue(SearchLockOut.glanceSearchButtonAllowed(GestureBindings.Defaults, enabled = false))
    }
}
