package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.lazy.LazyListState
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Test

class ColumnMaskShareTest {
    @Test
    fun theOtherRowsHideInTheVeryFrameTheRailIsTouched() {
        val column = HomeColumnState(LazyListState(), TestScope())
        assertEquals(0f, column.maskShare, 0f)

        column.onRailTouched()
        column.onSelected(3)

        assertEquals(1f, column.maskShare, 0f)
    }
}
