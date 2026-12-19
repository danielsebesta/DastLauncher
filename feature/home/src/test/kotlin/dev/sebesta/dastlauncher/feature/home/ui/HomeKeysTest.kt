package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performMouseInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyAction
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHost
import dev.sebesta.dastlauncher.core.ui.input.LauncherKeyHostOwner
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The launcher keys on home (accessibility-input spec rule 5) and the wheel (rule 9). */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeKeysTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<HomeEvent>()
    private val activity = Robolectric.buildActivity(KeyHostActivity::class.java).get()
    private val host = activity.keyHost

    private var state by mutableStateOf(
        HomeUiState.Ready(favouriteItems = PreviewData.favouriteItems, sections = PreviewData.homeSections),
    )

    @Test
    fun theIntentTableMapsEveryActionAndClampsSteps() {
        assertEquals(HomeKeyIntent.OpenMenu, homeKeyIntent(LauncherKeyAction.HomeMenu, 0, 5))
        assertEquals(HomeKeyIntent.OpenMenu, homeKeyIntent(LauncherKeyAction.ContextMenu, 0, 5))
        assertEquals(HomeKeyIntent.OpenSearch, homeKeyIntent(LauncherKeyAction.Search, 0, 5))
        assertEquals(HomeKeyIntent.JumpTo(1), homeKeyIntent(LauncherKeyAction.NextSection, 0, 5))
        assertEquals(HomeKeyIntent.JumpTo(5), homeKeyIntent(LauncherKeyAction.NextSection, 5, 5))
        assertEquals(HomeKeyIntent.JumpTo(0), homeKeyIntent(LauncherKeyAction.PreviousSection, 0, 5))
        assertEquals(HomeKeyIntent.JumpTo(2), homeKeyIntent(LauncherKeyAction.PreviousSection, 3, 5))
        assertEquals(HomeKeyIntent.JumpTo(0), homeKeyIntent(LauncherKeyAction.FirstSection, 4, 5))
        assertEquals(HomeKeyIntent.JumpTo(5), homeKeyIntent(LauncherKeyAction.LastSection, 1, 5))
        assertNull(homeKeyIntent(LauncherKeyAction.Dismiss, 0, 5))
    }

    private fun show() {
        compose.setContent {
            DastLauncherTheme {
                CompositionLocalProvider(LocalActivity provides activity) {
                    HomeScreen(state, onEvent = { events += it })
                }
            }
        }
    }

    @Test
    fun startAndGamepadXOpenHomesMenu() {
        show()

        assertTrue(host.dispatch(LauncherKeyAction.HomeMenu))
        assertTrue(host.dispatch(LauncherKeyAction.ContextMenu))

        assertEquals(listOf(HomeEvent.HomeMenuRequested, HomeEvent.HomeMenuRequested), events.relevant())
    }

    @Test
    fun yAndSelectOpenSearch() {
        show()

        assertTrue(host.dispatch(LauncherKeyAction.Search))

        assertEquals(listOf(HomeEvent.OpenSearchRequested), events.relevant())
    }

    @Test
    fun theNextSectionFromTheFavouritesOpensTheAppList() {
        show()

        assertTrue(host.dispatch(LauncherKeyAction.NextSection))
        compose.waitForIdle()

        assertTrue(events.contains(HomeEvent.AppListOpenChanged(true)))
    }

    @Test
    fun aWheelScrollDownAtRestOpensTheAppListAndUpDoesNot() {
        show()

        compose.onRoot().performMouseInput { scroll(delta = -3f) }
        compose.waitForIdle()
        assertFalse(events.contains(HomeEvent.AppListOpenChanged(true)))

        compose.onRoot().performMouseInput { scroll(delta = 3f) }
        compose.waitForIdle()
        assertTrue(events.contains(HomeEvent.AppListOpenChanged(true)))
    }

    @Test
    fun withASheetOpenHomeAnswersNoKeys() {
        state = state.copy(homeMenuOpen = true)
        show()

        assertFalse(host.dispatch(LauncherKeyAction.HomeMenu))
        assertFalse(host.dispatch(LauncherKeyAction.Search))
        assertEquals(emptyList<HomeEvent>(), events.relevant())
    }

    private fun List<HomeEvent>.relevant() =
        filterNot { it is HomeEvent.ColumnAtRestChanged || it is HomeEvent.TouchEnded }
            .filterNot { it is HomeEvent.AppListOpenChanged }
}

/** An activity that owns a key host, as the home activity does. */
internal class KeyHostActivity :
    ComponentActivity(),
    LauncherKeyHostOwner {
    override val keyHost = LauncherKeyHost()
}
