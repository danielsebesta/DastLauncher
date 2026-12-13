package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.feature.widgets.host.WidgetOrphanSweeper
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WidgetOrphanSweeperTest {
    private val host = FakeWidgetHostGateway()
    private val sweeper = WidgetOrphanSweeper(host)

    @Test
    fun `an id no placement holds is deleted`() {
        host.hold(1)
        host.hold(2)

        val deleted = sweeper.sweep(listOf(placement(appWidgetId = 1)))

        assertEquals(setOf(2), deleted)
        assertEquals(setOf(1), host.getAppWidgetIds())
    }

    @Test
    fun `the id of a widget that is still being set up is kept`() {
        host.hold(3)

        val deleted = sweeper.sweep(listOf(placement(appWidgetId = 3, pending = true)))

        assertEquals(emptySet<Int>(), deleted)
        assertEquals(setOf(3), host.getAppWidgetIds())
    }

    @Test
    fun `a placement whose id is gone does not make the sweep delete anything`() {
        host.hold(4)

        assertEquals(setOf(4), sweeper.sweep(emptyList()))
        assertEquals(emptySet<Int>(), sweeper.sweep(listOf(placement(appWidgetId = null))))
    }
}
