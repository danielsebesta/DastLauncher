package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w700dp-h840dp-xxhdpi")
class WideHomeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val home = HomeUiState.Ready(PreviewData.favouriteItems, PreviewData.homeSections)
    private var windowWidth by mutableStateOf(600.dp)

    private fun show(state: HomeUiState = home, width: Dp = 600.dp) {
        windowWidth = width
        compose.setContent {
            DastLauncherTheme { HomeScreen(state, onEvent = {}, modifier = Modifier.width(windowWidth)) }
        }
    }

    private fun rail() = compose.onNodeWithContentDescription(context.getString(R.string.home_rail_name))

    private fun jumpTo(entry: Float) {
        rail().performSemanticsAction(SemanticsActions.SetProgress) { it(entry) }
        compose.waitForIdle()
    }

    private fun row(label: String) = compose.onNodeWithText(label).fetchSemanticsNode().boundsInRoot

    private fun headingTop(section: String) = compose
        .onNodeWithContentDescription(context.getString(R.string.home_section_heading, section))
        .fetchSemanticsNode().boundsInRoot.top

    private fun assertSideBySide(first: String, second: String) {
        assertEquals(row(first).top, row(second).top, 1f)
        assertTrue(row(first).right < row(second).left)
    }

    @Test
    fun favouritesAndAppsStandInPairsUnderFullWidthHeadings() {
        show()
        assertSideBySide("Phone", "Messages")

        jumpTo(1f)

        assertSideBySide("Alarm", "Aplikace")
        assertTrue(headingTop("A") < row("Alarm").top)
        assertTrue(headingTop("B") > row("Aplikace").top)
    }

    @Test
    fun narrowingTheWindowKeepsTheOpenSection() {
        show()
        jumpTo(1f)

        compose.runOnIdle { windowWidth = 599.dp }

        assertEquals(1f, rail().fetchSemanticsNode().config[SemanticsProperties.ProgressBarRangeInfo].current)
        assertTrue(row("Alarm").top < row("Aplikace").top)
    }

    @Test
    fun editingFavouritesUsesOneColumn() {
        show(home.copy(editingFavourites = true))

        assertTrue(row("Phone").top < row("Messages").top)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
    fun aShortWindowKeepsOneColumn() {
        show(width = 800.dp)

        assertTrue(row("Phone").top < row("Messages").top)
    }
}
