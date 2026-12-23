package dev.sebesta.dastlauncher.feature.glance.steps

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

class PrimaryStepsSourceTest {
    private val counts = mutableMapOf<String, Long?>(PHONE to 9_000L, WATCH to 6_000L, FITNESS to 4_000L)
    private val counted = mutableListOf<String>()
    private val source = PrimaryStepsSource(canOpen = { it != PHONE })

    private suspend fun primary(now: LocalDateTime, sources: Set<String>) = source.of(now, sources) {
        counted += it
        counts[it]
    }

    @Test
    fun theAppWithTheMostStepsIsThePrimaryOne() = runTest {
        assertEquals(WATCH, primary(NOW, setOf(FITNESS, WATCH, PHONE)))
    }

    @Test
    fun theAppsAreComparedOnceAnHour() = runTest {
        repeat(3) { primary(NOW, setOf(FITNESS, WATCH)) }
        assertEquals(2, counted.size)

        counts[FITNESS] = 8_000L
        assertEquals(WATCH, primary(NOW.plusMinutes(54), setOf(FITNESS, WATCH)))
        assertEquals(FITNESS, primary(NOW.plusMinutes(55), setOf(FITNESS, WATCH)))
        assertEquals(4, counted.size)
    }

    @Test
    fun theAppsAreComparedAgainWhenOneComesBack() = runTest {
        primary(NOW, setOf(FITNESS, WATCH))
        counts[FITNESS] = 8_000L
        primary(NOW, setOf(WATCH))

        assertEquals(FITNESS, primary(NOW, setOf(FITNESS, WATCH)))
    }

    @Test
    fun aFailedReadIsTriedAgain() = runTest {
        counts[WATCH] = null
        assertEquals(FITNESS, primary(NOW, setOf(FITNESS, WATCH)))

        counts[WATCH] = 6_000L
        assertEquals(WATCH, primary(NOW, setOf(FITNESS, WATCH)))
    }

    @Test
    fun aSingleAppNeedsNoSecondRead() = runTest {
        assertEquals(FITNESS, primary(NOW, setOf(PHONE, FITNESS)))
        assertEquals(emptyList<String>(), counted)
    }

    @Test
    fun stepsCountedByThePhoneItselfHaveNoAppToOpen() = runTest {
        assertNull(primary(NOW, setOf(PHONE)))
        assertNull(primary(NOW, emptySet()))
    }

    private companion object {
        const val PHONE = "android"
        const val WATCH = "com.example.watch"
        const val FITNESS = "com.example.fitness"
        val NOW: LocalDateTime = LocalDateTime.of(2026, 12, 23, 9, 5)
    }
}
