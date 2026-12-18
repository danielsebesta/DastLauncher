package dev.sebesta.dastlauncher.feature.glance.clock

import org.junit.Assert.assertEquals
import org.junit.Test

class SpelledHourWordTest {
    private val numbers = arrayOf("null", "eins", "zwei")
    private val hours = arrayOf("null", "ein", "zwei")

    @Test
    fun `the hour word wins over the shared number word`() {
        assertEquals("ein", spelledHourWord(hours, numbers, hour = 1))
    }

    @Test
    fun `a short hour array falls back to the number word`() {
        assertEquals("zwei", spelledHourWord(arrayOf("null"), numbers, hour = 2))
    }

    @Test
    fun `a blank hour word falls back to the number word`() {
        assertEquals("eins", spelledHourWord(arrayOf("null", " "), numbers, hour = 1))
    }
}
