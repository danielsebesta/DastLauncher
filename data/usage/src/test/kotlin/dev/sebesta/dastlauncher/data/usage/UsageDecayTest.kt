package dev.sebesta.dastlauncher.data.usage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test
    fun `a zero score stays zero however old it is`() {
        val zero = UsageRecord(score = 0.0, lastUsedMillis = lastUsed)
        val now = lastUsed + 365 * MILLIS_PER_DAY.toLong()
        assertEquals(0.0, UsageDecay.decayed(zero, now, halfLifeDays = 4), EPSILON)
    }

    @Test
    fun `very old scores decay towards zero without going negative`() {
        val now = lastUsed + 3650 * MILLIS_PER_DAY.toLong()
        val decayed = UsageDecay.decayed(record, now, halfLifeDays = 4)
        assertTrue(decayed >= 0.0)
        assertTrue(decayed < 1e-200)
    }

    @Test
    fun `quicker ranking speeds decay the same record further`() {
        val now = lastUsed + 14 * MILLIS_PER_DAY.toLong()
        val slowly = UsageDecay.decayed(record, now, checkNotNull(RankingSpeed.Slowly.halfLifeDays))
        val normal = UsageDecay.decayed(record, now, checkNotNull(RankingSpeed.Normal.halfLifeDays))
        val quickly = UsageDecay.decayed(record, now, checkNotNull(RankingSpeed.Quickly.halfLifeDays))
        assertTrue(slowly > normal)
        assertTrue(normal > quickly)
    }

    @Test
    fun `ranking speeds carry their half lives and Off records nothing`() {
        assertEquals(null, RankingSpeed.Off.halfLifeDays)
        assertEquals(30, RankingSpeed.Slowly.halfLifeDays)
        assertEquals(14, RankingSpeed.Normal.halfLifeDays)
        assertEquals(4, RankingSpeed.Quickly.halfLifeDays)
    }
}
