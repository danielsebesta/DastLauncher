package dev.sebesta.dastlauncher.core.common

import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DispatchersModuleTest {
    @Test
    fun `io qualifier provides the IO dispatcher`() {
        assertEquals(Dispatchers.IO, DispatchersModule.ioDispatcher())
    }

    @Test
    fun `default qualifier provides the Default dispatcher`() {
        assertEquals(Dispatchers.Default, DispatchersModule.defaultDispatcher())
    }

    @Test
    fun `the two qualifiers provide different dispatchers`() {
        assertNotEquals(DispatchersModule.ioDispatcher(), DispatchersModule.defaultDispatcher())
    }
}
