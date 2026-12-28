package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.LocalWidgetColumnPadding
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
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
class HomeWidgetSlotTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun ready(thumbSide: ThumbSide = ThumbSide.Right) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.homeSections,
        preferences = HomePreferences(thumbSide = thumbSide),
    )

    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded || event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
    }

    private fun show(state: HomeUiState, header: @Composable () -> Unit = {}) {
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = ::record, header = header) } }
    }

    private fun longPressAt(position: Offset) {
        compose.onRoot().performTouchInput { down(position) }
        compose.mainClock.advanceTimeBy(LONG_PRESS_MILLIS)
        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
    }

    @Test
    fun aLongPressOnEmptySpaceAsksForTheHomeMenu() {
        show(ready())

        longPressAt(Offset(300f, BARE_WALLPAPER_Y))

        assertEquals(listOf<HomeEvent>(HomeEvent.HomeMenuRequested), events)
    }

    @Test
    fun homeOffersAnAddWidgetActionForScreenReaders() {
        show(ready())

        compose.onNodeWithText("Phone").assertIsDisplayed()
        val actions = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes().flatMap { it.config[SemanticsActions.CustomActions] }

        actions.first { it.label == string(R.string.home_action_add_widget) }.action()
        assertEquals(listOf<HomeEvent>(HomeEvent.AddWidgetRequested), events)
    }

    private fun showWithWidget(longPresses: MutableList<Unit>) {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = ready(),
                    onEvent = ::record,
                    widget = { slot ->
                        slot.onLongPress = { longPresses += Unit }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                                .testTag(WIDGET_TAG)
                                .onGloballyPositioned { slot.bounds = it.boundsInWindow() },
                        )
                    },
                )
            }
        }
    }

    @Test
    fun theWidgetSlotIsDrawnAboveTheFavourites() {
        showWithWidget(mutableListOf())

        val widgetBottom = compose.onNodeWithTag(WIDGET_TAG).getBoundsInRoot().bottom
        val firstRowTop = compose.onNodeWithText("Phone").getBoundsInRoot().top
        assertTrue(widgetBottom <= firstRowTop)
    }

    @Test
    fun theWidgetMarginsKeepTheRailFreeOnEitherThumbSide() {
        var thumbSide by mutableStateOf(ThumbSide.Right)
        lateinit var margins: PaddingValues
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = ready(thumbSide),
                    onEvent = ::record,
                    widget = { margins = LocalWidgetColumnPadding.current },
                )
            }
        }

        compose.waitForIdle()
        assertTrue(margins.calculateRightPadding(LayoutDirection.Ltr) >= Sizes.MinTouchTarget)

        thumbSide = ThumbSide.Left
        compose.waitForIdle()
        assertTrue(margins.calculateLeftPadding(LayoutDirection.Ltr) >= Sizes.MinTouchTarget)
    }

    @Test
    fun aLongPressOnTheWidgetOpensItsOptionsAndNotThePicker() {
        val longPresses = mutableListOf<Unit>()
        showWithWidget(longPresses)
        val center = compose.onNodeWithTag(WIDGET_TAG).fetchSemanticsNode().boundsInRoot.center

        longPressAt(center)

        assertEquals(1, longPresses.size)
        assertTrue(events.isEmpty())
    }

    @Test
    fun swipingUpOnTheWidgetDoesNotAskForSearch() {
        showWithWidget(mutableListOf())
        val center = compose.onNodeWithTag(WIDGET_TAG).fetchSemanticsNode().boundsInRoot.center

        compose.onRoot().performTouchInput {
            down(center)
            moveBy(Offset(0f, -200f))
            moveBy(Offset(0f, -200f))
            up()
        }
        compose.waitForIdle()

        assertTrue(events.none { it == HomeEvent.OpenSearchRequested })
    }

    @Test
    fun fullWidthWidgetSpansTheScreenWhileNonWidgetRowsKeepTheirInset() {
        showWithWidget(mutableListOf())

        val windowWidth = compose.onRoot().fetchSemanticsNode().boundsInRoot.width
        val widgetBounds = compose.onNodeWithTag(WIDGET_TAG).fetchSemanticsNode().boundsInRoot
        val firstRowBounds = compose.onNodeWithText("Phone").fetchSemanticsNode().boundsInRoot

        assertEquals(0f, widgetBounds.left, 1f)
        assertEquals(windowWidth, widgetBounds.right, 1f)
        assertEquals((48f + 8f - Sizes.RowPlateInset.value) * 3f, firstRowBounds.left, 1f)
    }
}

private const val WIDGET_TAG = "widget"
private const val LONG_PRESS_MILLIS = 1_000L
