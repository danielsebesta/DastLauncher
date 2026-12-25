package dev.sebesta.dastlauncher.home

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaverScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchOpenSaverTest {
    private val scope = SaverScope { true }

    private fun saved(process: String, open: Boolean) =
        with(searchOpenSaver(process)) { scope.save(mutableStateOf(open)) }

    @Test
    fun `an open search comes back after a rotation`() {
        assertEquals(true, searchOpenSaver("one").restore(saved("one", open = true)!!)?.value)
    }

    @Test
    fun `a new process starts at home because the typed text is gone`() {
        assertEquals(false, searchOpenSaver("two").restore(saved("one", open = true)!!)?.value)
    }

    @Test
    fun `a closed search is not remembered`() {
        assertNull(saved("one", open = false))
    }
}
