package dev.sebesta.dastlauncher.feature.search

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class KeepResultsAtStartTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val listState = LazyListState()
    private var text by mutableStateOf("ca")
    private var rows by mutableStateOf((0 until ROWS).toList())
    private val firstRowSeen = mutableListOf<Int>()
    private var height by mutableStateOf(400.dp)

    private fun show() {
        composeRule.setContent {
            val shown = rows
            KeepResultsAtStart(listState = listState, text = text, results = shown)
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(height).testTag(LIST).layout { measurable, constraints ->
                    val list = measurable.measure(constraints)
                    val rows = Snapshot.withoutReadObservation { listState.layoutInfo.visibleItemsInfo }
                    rows.firstOrNull()?.let { firstRowSeen += it.key as Int }
                    layout(list.width, list.height) { list.place(0, 0) }
                },
                state = listState,
                reverseLayout = true,
            ) {
                items(shown, key = { it }) { Text(text = "Row $it", modifier = Modifier.height(56.dp)) }
            }
        }
        composeRule.waitForIdle()
    }

    private fun nudge() {
        composeRule.runOnIdle { runBlocking { listState.scrollToItem(2, 10) } }
        composeRule.waitForIdle()
    }

    private fun assertAtStart() {
        assertEquals(0, listState.firstVisibleItemIndex)
        assertEquals(0, listState.firstVisibleItemScrollOffset)
    }

    @Test
    fun aNewLeadingResultBringsTheStartBack() {
        show()
        nudge()

        rows = listOf(NEW_ROW) + rows
        composeRule.waitForIdle()

        assertAtStart()
    }

    @Test
    fun aNewFirstResultIsAtTheStartInTheVeryFirstFrame() {
        show()
        firstRowSeen.clear()

        rows = listOf(NEW_ROW) + rows
        composeRule.waitForIdle()

        assertAtStart()
        assertEquals(setOf(NEW_ROW), firstRowSeen.toSet())
    }

    @Test
    fun theKeyboardShrinkingTheListBringsTheStartBack() {
        show()
        nudge()

        height = 240.dp
        composeRule.waitForIdle()

        assertAtStart()
    }

    @Test
    fun aNewTextGoesBackToTheBestMatch() {
        show()
        nudge()

        text = "cam"
        composeRule.waitForIdle()

        assertAtStart()
    }

    @Test
    fun afterTheUserDragsTheResultsTheyStayWhereTheUserLeftThem() {
        show()
        composeRule.onNodeWithTag(LIST).performTouchInput { swipeDown() }
        composeRule.waitForIdle()
        val index = listState.firstVisibleItemIndex
        assertTrue(index > 0)

        height = 240.dp
        rows = rows + NEW_ROW
        composeRule.waitForIdle()

        assertEquals(index, listState.firstVisibleItemIndex)
    }

    private companion object {
        const val LIST = "list"
        const val ROWS = 40
        const val NEW_ROW = 100
    }
}
