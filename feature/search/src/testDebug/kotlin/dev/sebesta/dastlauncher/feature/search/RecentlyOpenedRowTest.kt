package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import dev.sebesta.dastlauncher.feature.search.ui.RecentlyOpenedRow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
internal class RecentlyOpenedRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val opened = mutableListOf<String>()
    private val options = mutableListOf<String>()

    private fun show(fontScale: Float = 1f) = composeRule.setContent {
        val density = LocalDensity.current.density
        CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
            SearchPreviewTheme {
                RecentlyOpenedRow(
                    apps = SearchPreviewData.recentlyOpenedApps,
                    onOpen = { opened += it.label },
                    onOptions = { options += it.label },
                )
            }
        }
    }

    @Test
    fun aTileOpensItsAppAndALongPressOffersItsOptions() {
        show()

        composeRule.onNodeWithText("Camera").performClick()
        composeRule.onNodeWithText("Messages").performTouchInput { longClick() }

        assertEquals(listOf("Camera"), opened)
        assertEquals(listOf("Messages"), options)
    }

    @Test
    fun everyTileIsATouchTarget() {
        show()

        SearchPreviewData.recentlyOpenedApps.forEach { app ->
            composeRule.onNodeWithText(app.label)
                .assertIsDisplayed()
                .assertWidthIsAtLeast(48.dp)
                .assertHeightIsAtLeast(48.dp)
        }
    }

    @Test
    fun largeTextShowsFewerWiderTiles() {
        show(fontScale = 2f)

        composeRule.onNodeWithText("Docs").assertIsDisplayed()
        composeRule.onNodeWithText("Voice Recorder").assertDoesNotExist()
    }
}
