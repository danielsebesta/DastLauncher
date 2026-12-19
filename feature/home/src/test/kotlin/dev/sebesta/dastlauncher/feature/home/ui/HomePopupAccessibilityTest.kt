package dev.sebesta.dastlauncher.feature.home.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState
import dev.sebesta.dastlauncher.feature.home.HomeRowPopup
import dev.sebesta.dastlauncher.feature.home.HomeScreen
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class HomePopupAccessibilityTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun rowPopupHidesHomeRowsFromAccessibilityAndExposesItsTitle() {
        val popupContent = AppSheetContent(
            entryId = "maps",
            shownName = "Maps",
            systemLabel = "Maps",
            profile = ProfileKind.Personal,
        )
        val popupApp = AppEntry(
            id = AppEntryId("maps", "MapsActivity", 0),
            label = "Maps",
            profileKind = ProfileKind.Personal,
            section = "M",
        )
        val popup = HomeRowPopup(
            app = popupApp,
            bounds = SourceBounds(0, 0, 100, 100),
            ui = RowPopupUiState(
                content = popupContent,
                anchor = RowAnchor(0, 0, 100, 100),
            ),
        )
        val state = HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = PreviewData.homeSections,
            rowPopup = popup,
        )
        compose.setContent { DastLauncherTheme { HomeScreen(state, onEvent = {}) } }

        compose.onNodeWithText("Phone").assertDoesNotExist()
        compose.onNodeWithText("Maps").assertExists()
    }
}
