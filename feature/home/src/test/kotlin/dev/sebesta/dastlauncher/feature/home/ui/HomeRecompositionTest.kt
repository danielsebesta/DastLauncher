package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.LocalGlanceHomeMenuHost
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A home state change that does not concern the header or the column must not recompose them. The glance header's
 * host travels through a static composition local, and a new host on every home state used to recompose everything
 * under it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomeRecompositionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var headerCompositions = 0
    private var widgetCompositions = 0
    private val hostsSeen = mutableSetOf<Any>()

    private val onEvent: (HomeEvent) -> Unit = {}

    private var state by mutableStateOf<HomeUiState>(
        HomeUiState.Ready(favouriteItems = PreviewData.favouriteItems, sections = PreviewData.homeSections),
    )

    @Composable
    private fun CountingHeader() {
        hostsSeen += LocalGlanceHomeMenuHost.current
        SideEffect { headerCompositions++ }
        Box(Modifier.size(1.dp))
    }

    @Composable
    private fun CountingWidget() {
        SideEffect { widgetCompositions++ }
        Box(Modifier.size(1.dp))
    }

    private fun showHome() {
        compose.setContent {
            DastLauncherTheme {
                HomeScreen(
                    state = state,
                    onEvent = onEvent,
                    header = { CountingHeader() },
                    widget = { CountingWidget() },
                )
            }
        }
        compose.waitForIdle()
    }

    private fun changeUnrelatedState(times: Int) {
        repeat(times) {
            val ready = state as HomeUiState.Ready
            state = ready.copy(searchRequests = ready.searchRequests + 1)
            compose.waitForIdle()
        }
    }

    @Test
    fun `an unrelated home state change does not recompose the header`() {
        showHome()
        val before = headerCompositions

        changeUnrelatedState(times = STATE_CHANGES)

        assertEquals("header compositions after $STATE_CHANGES state changes", before, headerCompositions)
        assertEquals("glance menu hosts provided", 1, hostsSeen.size)
    }

    @Test
    fun `an unrelated home state change does not recompose the column's widget item`() {
        showHome()
        val before = widgetCompositions

        changeUnrelatedState(times = STATE_CHANGES)

        assertEquals("widget item compositions after $STATE_CHANGES state changes", before, widgetCompositions)
    }

    private companion object {
        const val STATE_CHANGES = 5
    }
}
