package dev.sebesta.dastlauncher.feature.glance.steps

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PrimaryStepsSourceTest {
    private val counts = mapOf("android" to 9_000L, "com.example.watch" to 6_000L, "com.example.fitness" to 4_000L)
    private val counted = mutableListOf<String>()

    private suspend fun primary(vararg sources: String) = primaryStepsSource(
        sources = sources.toSet(),
        canOpen = { it != "android" },
        countOf = {
            counted += it
            counts.getValue(it)
        },
    )

    @Test
    fun theAppWithTheMostStepsIsThePrimaryOne() = runTest {
        assertEquals("com.example.watch", primary("com.example.fitness", "com.example.watch", "android"))
    }

    @Test
    fun aSingleAppNeedsNoSecondRead() = runTest {
        assertEquals("com.example.fitness", primary("android", "com.example.fitness"))
        assertEquals(emptyList<String>(), counted)
    }

    @Test
    fun stepsCountedByThePhoneItselfHaveNoAppToOpen() = runTest {
        assertNull(primary("android"))
        assertNull(primary())
    }
}
