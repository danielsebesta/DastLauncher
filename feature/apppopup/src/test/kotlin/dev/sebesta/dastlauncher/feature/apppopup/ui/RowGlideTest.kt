package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RowGlideTest {
    @get:Rule
    val compose = createComposeRule()

    private var order by mutableStateOf(listOf("a", "b"))

    private fun topOf(row: String) = compose.onNodeWithTag(row).getUnclippedBoundsInRoot().top.value

    @Test
    fun aRowThatMakesRoomStartsWhereItWas() {
        compose.setContent {
            DastLauncherTheme {
                Column {
                    order.forEachIndexed { index, row ->
                        key(row) { Box(Modifier.glidesToPlace(index, carried = false).testTag(row).size(ROW)) }
                    }
                }
            }
        }
        val before = topOf("b")
        compose.mainClock.autoAdvance = false

        order = listOf("b", "a")
        compose.mainClock.advanceTimeByFrame()
        assertEquals(before, topOf("b"), 1f)

        compose.mainClock.advanceTimeBy(PART_OF_THE_WAY)
        assertTrue(topOf("b") < before)
        compose.mainClock.advanceTimeBy(LONG_ENOUGH)
        assertEquals(0f, topOf("b"), 1f)
    }

    private companion object {
        val ROW = 56.dp
        const val PART_OF_THE_WAY = 80L
        const val LONG_ENOUGH = 2_000L
    }
}
