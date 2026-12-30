package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeMessage
import dev.sebesta.dastlauncher.feature.home.HomePressRequest
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeGesturesUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val events = mutableListOf<HomeEvent>()
    private val vibrations = mutableListOf<HapticFeedbackType>()
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun string(id: Int, vararg args: Any) = context.getString(id, *args)

    private fun ready(gestures: GestureBindings = GestureBindings.Defaults) = HomeUiState.Ready(
        favouriteItems = PreviewData.favouriteItems,
        sections = PreviewData.homeSections,
        preferences = HomePreferences(),
        gestures = gestures,
    )

    private fun record(event: HomeEvent) {
        val settleSignal = event is HomeEvent.TouchEnded || event is HomeEvent.ColumnAtRestChanged ||
            event is HomeEvent.AppListOpenChanged
        if (!settleSignal) events += event
    }

    private fun show(state: HomeUiState) {
        compose.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides RecordingHaptics(vibrations)) {
                DastLauncherTheme { HomeScreen(state, onEvent = ::record) }
            }
        }
    }

    private class RecordingHaptics(private val vibrations: MutableList<HapticFeedbackType>) : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            vibrations += hapticFeedbackType
        }
    }

    private fun swipeEmptySpaceIn(distance: Dp, millis: Long) {
        val steps = millis / SWIPE_STEP_MILLIS
        compose.onRoot().performTouchInput {
            down(Offset(300f, BARE_WALLPAPER_Y))
            repeat(steps.toInt()) { moveBy(Offset(0f, distance.toPx() / steps), SWIPE_STEP_MILLIS) }
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun aSlowPullUnderTheDistanceAsksForNothingAndNeverVibrates() {
        show(ready())

        swipeEmptySpaceIn(distance = (-60).dp, millis = 600)
        swipeEmptySpaceIn(distance = 60.dp, millis = 600)

        assertTrue(events.isEmpty())
        assertTrue(vibrations.isEmpty())
    }

    @Test
    fun aLongPullUpAsksForSearchOnReleaseWithOneVibration() {
        show(ready())

        swipeEmptySpaceIn(distance = (-120).dp, millis = 600)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
        assertEquals(listOf(HapticFeedbackType.GestureThresholdActivate), vibrations)
    }

    @Test
    fun aQuickShortFlickUpAsksForSearchWithOneVibration() {
        show(ready())

        swipeEmptySpaceIn(distance = (-70).dp, millis = 30)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
        assertEquals(listOf(HapticFeedbackType.GestureThresholdActivate), vibrations)
    }

    @Test
    fun pullingAndFlickingDownAskForTheShadeWithOneVibrationEach() {
        show(ready())

        swipeEmptySpaceIn(distance = 120.dp, millis = 600)
        swipeEmptySpaceIn(distance = 50.dp, millis = 30)

        assertEquals(List(2) { HomeEvent.NotificationShadeRequested }, events)
        assertEquals(List(2) { HapticFeedbackType.GestureThresholdActivate }, vibrations)
    }

    private fun rail() = compose.onNodeWithContentDescription(string(R.string.home_rail_name))

    private fun railProgress() = rail().fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current

    private fun rowTop(label: String) = compose.onNodeWithText(label).fetchSemanticsNode().boundsInRoot.top

    private fun noListShows() = compose
        .onAllNodesWithContentDescription(string(R.string.home_section_heading, "A"))
        .fetchSemanticsNodes().isEmpty() &&
        compose.onAllNodesWithText("Alarm").fetchSemanticsNodes().isEmpty()

    private fun swipeEmptySpace(dyPx: Float) {
        compose.onRoot().performTouchInput {
            down(Offset(300f, BARE_WALLPAPER_Y))
            moveBy(Offset(0f, dyPx / 2))
            moveBy(Offset(0f, dyPx / 2))
            up()
        }
        compose.waitForIdle()
    }

    private fun doubleTapRail() {
        val strip = rail().fetchSemanticsNode().boundsInRoot
        val tapPoint = Offset(strip.center.x, strip.top + strip.height * 0.4f)
        compose.onRoot().performTouchInput {
            down(tapPoint)
            advanceEventTime(40L)
            up()
            advanceEventTime(80L)
            down(tapPoint)
            advanceEventTime(40L)
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun swipingUpWhenBoundToNothingDoesNothing() {
        show(ready(gestures = GestureBindings.Defaults.with(ConfigurableGesture.SwipeUp, GestureAction.Nothing)))

        swipeEmptySpace(dyPx = -400f)

        assertTrue(events.isEmpty())
    }

    @Test
    fun swipingUpWhenBoundToLockScreenRequestsLock() {
        show(ready(gestures = GestureBindings.Defaults.with(ConfigurableGesture.SwipeUp, GestureAction.LockScreen)))

        swipeEmptySpace(dyPx = -400f)

        assertEquals(listOf<HomeEvent>(HomeEvent.LockScreenRequested), events)
    }

    @Test
    fun doubleTappingTheRailLocksWhenOptedInAndKeepsHomeAtRest() {
        show(ready(gestures = GestureBindings.Defaults.with(ConfigurableGesture.DoubleTap, GestureAction.LockScreen)))

        doubleTapRail()

        assertEquals(listOf<HomeEvent>(HomeEvent.LockScreenRequested), events)
        assertTrue(noListShows())
        assertEquals(TOP_LINE, rowTop("Phone"), 1f)
    }

    @Test
    fun singleTapOnTheRailStillOpensTheListWhenRailDoubleTapIsOptedIn() {
        show(ready(gestures = GestureBindings.Defaults.with(ConfigurableGesture.DoubleTap, GestureAction.LockScreen)))
        val strip = rail().fetchSemanticsNode().boundsInRoot
        val tapPoint = Offset(strip.center.x, strip.top + strip.height * 0.4f)

        compose.onRoot().performTouchInput {
            down(tapPoint)
            advanceEventTime(40L)
            up()
        }
        compose.waitForIdle()

        assertTrue(events.isEmpty())
        assertTrue(railProgress() > 0f)
    }

    @Test
    fun doubleTappingTheRailDoesNotLockWhenNotOptedIn() {
        show(ready(gestures = GestureBindings.Defaults))

        doubleTapRail()

        assertTrue(events.none { it == HomeEvent.LockScreenRequested })
    }

    @Test
    fun lockScreenUnavailableShowsTheFallbackSnackbarAndAccessibilityActionStaysReachable() {
        show(
            ready(gestures = GestureBindings.Defaults.with(ConfigurableGesture.DoubleTap, GestureAction.LockScreen))
                .copy(message = HomeMessage.ScreenLockUnavailable),
        )

        compose.onNodeWithText(string(R.string.home_screen_lock_unavailable)).assertIsDisplayed()
        val action = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes()
            .flatMap { it.config[SemanticsActions.CustomActions] }
            .first { it.label == string(R.string.home_action_lock_screen) }
        compose.runOnUiThread { action.action() }

        assertTrue(HomeEvent.LockScreenRequested in events)
    }

    @Test
    fun homeMenuStaysReachableWithoutGesturesAndBoundActionsUpdateWithoutDuplicates() {
        var bindings by mutableStateOf(GestureBindings.AllNothing)
        compose.setContent {
            DastLauncherTheme { HomeScreen(ready(bindings), onEvent = ::record) }
        }
        fun actions() = compose.onNodeWithContentDescription(string(R.string.home_rail_action_home))
            .fetchSemanticsNode().config[SemanticsActions.CustomActions].associateBy { it.label }

        val fixed = actions()
        assertTrue(string(R.string.home_action_notifications) !in fixed)
        assertTrue(string(R.string.home_action_quick_settings) !in fixed)
        compose.runOnUiThread { fixed.getValue(string(R.string.home_menu_title)).action() }
        assertEquals(listOf(HomeEvent.HomeMenuRequested), events)

        val maps = PreviewData.apps.first { it.label == "Maps" }
        val app = GestureAction.OpenApp(maps.id.packageName, maps.id.activityName, BoundAppProfile.Personal)
        bindings = GestureBindings(
            swipeUp = GestureAction.QuickSettings,
            doubleTap = app,
            homeWhileHome = GestureAction.QuickSettings,
        )
        val updated = actions()
        assertEquals(fixed.size + 3, updated.size)
        val all = compose.onNodeWithContentDescription(string(R.string.home_rail_action_home))
            .fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(updated.size, all.size)
        compose.runOnUiThread {
            updated.getValue(string(R.string.home_action_quick_settings)).action()
            updated.getValue(string(R.string.home_action_notifications)).action()
            updated.getValue(string(R.string.home_dast_open_app, maps.label)).action()
        }
        assertEquals(
            listOf(
                HomeEvent.HomeMenuRequested,
                HomeEvent.QuickSettingsRequested,
                HomeEvent.NotificationShadeRequested,
                HomeEvent.BoundAppRequested(app),
            ),
            events,
        )
    }

    @Test
    fun homePressRequestsUseTheColumnAndHostDispatchersOnceEach() {
        var state by mutableStateOf(ready())
        compose.setContent {
            DastLauncherTheme { HomeScreen(state, onEvent = ::record) }
        }
        compose.waitForIdle()
        state = state.copy(homePressRequest = HomePressRequest(1, HomeEvent.QuickSettingsRequested))
        compose.waitForIdle()
        state = state.copy(gestures = GestureBindings.AllNothing)
        compose.waitForIdle()
        state = state.copy(homePressRequest = HomePressRequest(2, HomeEvent.OpenAppListRequested))
        compose.waitForIdle()

        assertEquals(listOf(HomeEvent.QuickSettingsRequested, HomeEvent.OpenAppListRequested), events)
        assertTrue(railProgress() > 0f)
    }

    @Test
    fun longPressingAnAppInTheListRequestsItsAppSheet() {
        show(
            ready().copy(
                favouriteItems = emptyList(),
                sections = listOf(AppSection("A", PreviewData.sections.first().entries).toHomeSection()),
            ),
        )
        rail().performSemanticsAction(SemanticsActions.SetProgress) { it(1f) }
        compose.waitForIdle()
        events.clear()

        compose.onNodeWithText("Alarm").performTouchInput { longClick() }
        compose.waitForIdle()

        val alarm = PreviewData.sections.first().entries.first { it.label == "Alarm" }
        assertEquals(listOf<HomeEvent>(HomeEvent.AppOptionsRequested(alarm)), events)
    }

    private companion object {
        const val TOP_LINE = 336f
    }
}

private const val SWIPE_STEP_MILLIS = 10L
