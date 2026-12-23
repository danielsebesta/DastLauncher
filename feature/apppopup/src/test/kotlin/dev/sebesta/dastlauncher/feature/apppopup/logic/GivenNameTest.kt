package dev.sebesta.dastlauncher.feature.apppopup.logic

import org.junit.Assert.assertEquals
import org.junit.Test

class GivenNameTest {
    @Test
    fun aPersonIsCalledByTheGivenName() {
        assertEquals("Alice", givenName("Alice Nováková"))
        assertEquals("Jean-Luc", givenName("Jean-Luc Picard"))
        assertEquals("Олена", givenName("Олена Шевченко"))
    }

    @Test
    fun titlesHandlesAndNumbersStayWhole() {
        assertEquals("Dr. Novák", givenName("Dr. Novák"))
        assertEquals("J Novák", givenName("J Novák"))
        assertEquals("+420 601 000 000", givenName("+420 601 000 000"))
        assertEquals("tomas_99", givenName("tomas_99"))
    }
}
