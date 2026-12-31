package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.lazy.grid.LazyGridState
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Test

class ColumnMaskShareTest {
    @Test
    fun theOtherRowsDimInTheVeryFrameTheRailIsTouched() {
        val column = HomeColumnState(LazyGridState(), TestScope())
        assertEquals(0f, column.maskShare, 0f)

        column.onRailTouched()
        column.onSelected(3)

        assertEquals(1f, column.maskShare, 0f)
    }
}
