package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class RowInRailZoneTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private var shown by mutableStateOf(Case(ThumbSide.Right, LayoutDirection.Ltr, fromEdge = 0f, listOpen = false))
    private var started = false

    private data class Case(
        val side: ThumbSide,
        val direction: LayoutDirection,
        val fromEdge: Float,
        val listOpen: Boolean,
    ) {
        val app = if (listOpen) "Docs" else "Messages"
        val x = if (side == ThumbSide.Right) fromEdge * DENSITY else (WIDTH_DP - fromEdge) * DENSITY
        val inward = if (side == ThumbSide.Right) 1f else -1f
    }

    @Test
    fun aTapOpensTheApp() = onEveryRow { case ->
        touch { click(it) }

        assertEquals("$case", listOf(case.app), launched())
        assertEquals("$case", 1, asked().size)
    }

    @Test
    fun aLongPressOpensTheAppSheet() = onEveryRow { case ->
        touch { longClick(it) }

        val expected = HomeEvent.AppOptionsRequested(PreviewData.apps.first { it.label == case.app })
        assertEquals("$case", listOf<HomeEvent>(expected), asked())
    }

    @Test
    fun aSidewaysSwipeOpensTheRowPopup() = onEveryRow { case ->
        touch { start ->
            down(start)
            repeat(STEPS) { moveBy(Offset(case.inward * STEP_PX, 0f), STEP_MILLIS) }
            up()
        }

        assertEquals("$case", listOf(case.app), popups())
    }

    @Test
    fun aSlideUpOrDownScrubsAndTheRowDoesNothing() = onEveryRow { case ->
        listOf(-1f, 1f).forEach { way ->
            open(case)
            var end = 0f
            touch { start ->
                down(start)
                repeat(STEPS) { moveBy(Offset(case.inward, way * STEP_PX), STEP_MILLIS) }
                end = start.y + way * STEPS * STEP_PX
                moveBy(Offset(case.inward, 0f), LONGER_THAN_A_LONG_PRESS)
            }
            assertLetterUnder(case, end, way)
            compose.onRoot().performTouchInput { up() }
            compose.waitForIdle()

            assertLetterUnder(case, end, way)
            assertTrue("$case ${asked()}", asked().isEmpty())
        }
    }

    @Test
    fun besideNoRowATapReachesTheRailAsFarAsTheRowMarginAndNoFurther() {
        val reach = HomeTokens.RowStartMargin.value
        PLACES.forEach { (side, direction) ->
            listOf(reach - 1f to true, reach + 1f to false).forEach { (fromEdge, reaches) ->
                val case = Case(side, direction, fromEdge, listOpen = false)
                open(case)

                compose.onRoot().performTouchInput { click(Offset(case.x, BELOW_THE_ROWS_DP * DENSITY)) }
                compose.waitForIdle()

                assertEquals("$case", reaches, HomeEvent.AppListOpenChanged(true) in events)
            }
        }
    }

    private fun onEveryRow(check: (Case) -> Unit) {
        PLACES.forEach { (side, direction) ->
            listOf(false, true).forEach { listOpen ->
                FROM_EDGE.forEach { fromEdge ->
                    val case = Case(side, direction, fromEdge, listOpen)
                    open(case)
                    assertTrue("$case is on the row", row().contains(Offset(case.x, row().center.y)))
                    check(case)
                }
            }
        }
    }

    private fun open(case: Case) {
        shown = case.copy(fromEdge = -1f)
        if (!started) start()
        compose.waitForIdle()
        shown = case
        compose.waitForIdle()
        if (case.listOpen) {
            compose.onNodeWithTag(HomeTestTags.RAIL).performSemanticsAction(SemanticsActions.SetProgress) { it(4f) }
            compose.waitForIdle()
        }
        events.clear()
    }

    private fun start() {
        started = true
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides shown.direction) {
                DastLauncherTheme {
                    key(shown) { HomeScreen(ready(shown.side), onEvent = { events += it }) }
                }
            }
        }
    }

    private fun ready(side: ThumbSide) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.homeSections,
        preferences = HomePreferences(
            thumbSide = side,
            railLook = RailLook(spacingPercent = RailLook.FULL_SPACING_PERCENT),
        ),
    )

    private fun touch(gesture: TouchInjectionScope.(Offset) -> Unit) {
        val start = Offset(shown.x, row().center.y)
        compose.onRoot().performTouchInput { gesture(start) }
        compose.waitForIdle()
    }

    private fun row(): Rect = compose.onNodeWithText(shown.app).fetchSemanticsNode().boundsInRoot

    private fun strip() = compose.onNodeWithTag(HomeTestTags.RAIL).fetchSemanticsNode()

    private fun shownLetter(): Int = strip().config[SemanticsProperties.ProgressBarRangeInfo].current.toInt()

    private fun assertLetterUnder(case: Case, y: Float, way: Float) {
        val reached = letterAt(y)
        val held = letterAt(y - way * RailConfig.DEFAULT_HYSTERESIS * pitch())
        assertTrue("$case shows ${shownLetter()}, finger on $reached", shownLetter() in listOf(reached, held))
    }

    private fun pitch(): Float {
        val range = strip().config[SemanticsProperties.ProgressBarRangeInfo].range
        return strip().boundsInRoot.height / (range.endInclusive.toInt() + 2)
    }

    private fun letterAt(y: Float): Int {
        val pitch = pitch()
        return ((y - strip().boundsInRoot.top - pitch / 2) / pitch).toInt()
    }

    private fun asked(): List<HomeEvent> = events.filterNot {
        it is HomeEvent.TouchEnded || it is HomeEvent.ColumnAtRestChanged || it is HomeEvent.AppListOpenChanged
    }

    private fun popups(): List<String> =
        events.filterIsInstance<HomeEvent.RowPopupRequested>().map { it.app.label }

    private fun launched(): List<String> =
        events.filterIsInstance<HomeEvent.AppLaunchRequested>().map { it.app.label }

    private companion object {
        const val DENSITY = 3f
        const val WIDTH_DP = 360f
        const val BELOW_THE_ROWS_DP = 500f
        const val STEPS = 8
        const val STEP_PX = 20f
        const val STEP_MILLIS = 16L
        const val LONGER_THAN_A_LONG_PRESS = 900L
        val FROM_EDGE = listOf(13f, 18f, 23f)
        val PLACES = ThumbSide.entries.flatMap { side -> LayoutDirection.entries.map { side to it } }
    }
}
