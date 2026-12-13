package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostLifecycle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetHostLifecycleTest {
    private val host = FakeWidgetHostGateway()
    private val lifecycle = WidgetHostLifecycle(host)

    @Test
    fun `the host listens from start to stop`() {
        lifecycle.onStart()
        assertTrue(host.listening)

        lifecycle.onStop()
        assertFalse(host.listening)
    }

    @Test
    fun `a stop that has no start does nothing and a second start does not listen twice`() {
        lifecycle.onStop()
        assertFalse(host.listening)

        lifecycle.onStart()
        lifecycle.onStart()
        lifecycle.onStop()
        assertFalse(host.listening)
    }
}
