package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The favourites picker as the user meets it: the ticked suggestions section above the lettered list, ticking
 * another app, narrowing the list from the search field and finishing with Done.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class FavouritePickerScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<FavouritePickerEvent>()

    private val phoneId = id("dialer")
    private val mapsId = id("maps")

    private val state = FavouritePickerState(
        sections = listOf(
            FavouritePickerSection(
                "M",
                listOf(FavouritePickerRow(mapsId, "Maps", isSelected = false)),
            ),
            FavouritePickerSection(
                "P",
                listOf(FavouritePickerRow(phoneId, "Phone", isSelected = true)),
            ),
        ),
        selectedCount = 1,
        isLoading = false,
    )

    @Test
    fun tickingARowAndFinishingReportTheirEvents() {
        composeRule.setContent {
            DastLauncherTheme { FavouritePickerScreen(state = state, onEvent = { events.add(it) }) }
        }

        composeRule.onNodeWithText("Phone").assertIsOn()
        composeRule.onNodeWithText("Maps").assertIsOff()

        composeRule.onNodeWithText("Maps").performClick()
        composeRule.onNodeWithText("Done").performClick()

        assertEquals(
            listOf<FavouritePickerEvent>(
                FavouritePickerEvent.Toggled(mapsId),
                FavouritePickerEvent.Confirmed,
            ),
            events,
        )
    }

    @Test
    fun typingInTheSearchFieldReportsTheQuery() {
        composeRule.setContent {
            DastLauncherTheme { FavouritePickerScreen(state = state, onEvent = { events.add(it) }) }
        }

        composeRule.onNodeWithText("Search apps").performTextInput("map")

        assertEquals(listOf<FavouritePickerEvent>(FavouritePickerEvent.QueryChanged("map")), events)
    }

    @Test
    fun theSuggestionsSectionLeadsTickedAndTicksInPlace() {
        val withSuggestions = state.copy(
            suggestions = listOf(FavouritePickerRow(phoneId, "Phone", isSelected = true)),
            sections = listOf(
                FavouritePickerSection(
                    "M",
                    listOf(FavouritePickerRow(mapsId, "Maps", isSelected = false)),
                ),
            ),
        )
        composeRule.setContent {
            DastLauncherTheme { FavouritePickerScreen(state = withSuggestions, onEvent = { events.add(it) }) }
        }

        composeRule.onNodeWithText("Suggested").assertExists()
        composeRule.onNodeWithText("Phone").assertIsOn()
        composeRule.onNodeWithText("Phone").performClick()

        assertEquals(listOf<FavouritePickerEvent>(FavouritePickerEvent.Toggled(phoneId)), events)
    }

    @Test
    fun backReportsACancel() {
        composeRule.setContent {
            DastLauncherTheme { FavouritePickerScreen(state = state, onEvent = { events.add(it) }) }
        }

        composeRule.onNodeWithText("Back").performClick()

        assertEquals(listOf<FavouritePickerEvent>(FavouritePickerEvent.CancelRequested), events)
    }

    private fun id(packageName: String) = AppEntryId(
        packageName = "com.example.$packageName",
        activityName = "com.example.$packageName.Main",
        profileSerial = 0,
    )
}
