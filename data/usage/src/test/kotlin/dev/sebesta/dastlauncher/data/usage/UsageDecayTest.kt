package dev.sebesta.dastlauncher.data.usage

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.sqrt

/** The exponential fade of a usage score, and the clock that reads behind the record it fades. */
class UsageDecayTest {
    private val lastUsed = 1_700_000_000_000L
    private val record = UsageRecord(score = 8.0, lastUsedMillis = lastUsed)

    @Test
    fun `a record read at the moment it was last used keeps its score`() {
        assertScore(8.0, halfLife = 14, elapsedDays = 0.0)
    }

    @Test
    fun `the score halves at every half life whatever the ranking speed`() {
        listOf(RankingSpeed.Quickly, RankingSpeed.Normal, RankingSpeed.Slowly).forEach { speed ->
            val halfLife = checkNotNull(speed.halfLifeDays)
            assertScore(8.0, halfLife, elapsedDays = 0.0, message = speed.name)
            assertScore(4.0, halfLife, elapsedDays = halfLife.toDouble(), message = speed.name)
            assertScore(2.0, halfLife, elapsedDays = halfLife * 2.0, message = speed.name)
            assertScore(1.0, halfLife, elapsedDays = halfLife * 3.0, message = speed.name)
        }
    }

    @Test
    fun `half a half life leaves the score divided by the square root of two`() {
        assertScore(8.0 / sqrt(2.0), halfLife = 14, elapsedDays = 7.0)
    }

    @Test
    fun `a clock that reads earlier than the record never raises its score`() {
        listOf(-30.0, -1.0, -0.5).forEach { shift ->
            assertScore(8.0, halfLife = 14, elapsedDays = shift, message = "$shift days behind")
        }
    }

    private fun assertScore(expected: Double, halfLife: Int, elapsedDays: Double, message: String = "") {
        val now = lastUsed + (elapsedDays * MILLIS_PER_DAY).toLong()
        assertEquals(message, expected, UsageDecay.decayed(record, now, halfLife), EPSILON)
    }

    private companion object {
        const val MILLIS_PER_DAY = 86_400_000.0
        const val EPSILON = 1e-9
    }
}
