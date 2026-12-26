package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import dev.sebesta.dastlauncher.core.model.WeatherCondition
import dev.sebesta.dastlauncher.core.model.WeatherSnapshot
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherSettingsState
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SettingsRowRhythmTest(private val language: String) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theWeatherRowsKeepToOneLinePerTextInEveryState() {
        RuntimeEnvironment.setQualifiers("+$language-w360dp-h2400dp-xhdpi")
        var weather by mutableStateOf(WeatherStates.first())
        composeRule.setContent {
            SettingsPreviewTheme {
                SettingsScreen(state = SettingsPreviewData.glance, onEvent = {}, weather = weather)
            }
        }

        val broken = WeatherStates.flatMap { next ->
            weather = next
            composeRule.waitForIdle()
            brokenTexts()
        }

        assertEquals(emptyList<String>(), broken)
    }

    @Test
    fun everyRowKeepsToOneLinePerText() {
        RuntimeEnvironment.setQualifiers("+$language-w360dp-h2400dp-xhdpi")
        var state by mutableStateOf(Pages.first())
        composeRule.setContent { SettingsPreviewTheme { SettingsScreen(state = state, onEvent = {}) } }

        val broken = Pages.flatMap { next ->
            state = next
            composeRule.waitForIdle()
            brokenTexts().map { "${next.page}: $it" }
        }

        assertEquals(emptyList<String>(), broken)
    }

    private fun brokenTexts(): List<String> {
        val texts = composeRule.onAllNodes(hasLayout, useUnmergedTree = true).fetchSemanticsNodes()
            .map { it.layout() }
        assertTrue("no rows", texts.size > 2)
        return texts.filter {
            it.lineCount > 1 || it.isLineEllipsized(it.lineCount - 1) || '\u00b7' in it.layoutInput.text
        }.map { it.layoutInput.text.toString() }
    }

    private fun SemanticsNode.layout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        return results.single()
    }

    companion object {
        private val hasLayout = SemanticsMatcher("has a text layout") { node ->
            SemanticsActions.GetTextLayoutResult in node.config
        }

        private val Languages = listOf(
            "en", "ar", "cs", "de", "es", "fr", "hu", "it", "iw", "nl", "pl", "pt-rBR", "sk", "tr", "uk",
        )

        private val Pages = listOf(
            SettingsPreviewData.root.copy(privateSpaceSupported = true),
            SettingsPreviewData.theme,
            SettingsPreviewData.text,
            SettingsPreviewData.icons,
            SettingsPreviewData.home,
            SettingsPreviewData.rail,
            SettingsPreviewData.glance,
            SettingsPreviewData.dastButton,
            SettingsPreviewData.notifications,
            SettingsPreviewData.gestures,
            SettingsPreviewData.search,
            SettingsPreviewData.privacy,
            SettingsPreviewData.about,
        )

        private val WeatherStates = listOf(
            WeatherSettingsState(enabled = true),
            WeatherSettingsState(enabled = true, hasToken = true, snapshot = reading(System.currentTimeMillis())),
            WeatherSettingsState(enabled = true, unit = WeatherUnit.Fahrenheit, snapshot = reading(0L)),
        )

        private fun reading(timestampEpochMs: Long) = WeatherSnapshot(
            timestampEpochMs = timestampEpochMs,
            temperatureC = 8.0,
            condition = WeatherCondition.Rain,
            locationLabel = null,
            tempMinC = null,
            tempMaxC = null,
            precipProbabilityPercent = null,
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<String>> = Languages.map { arrayOf(it) }
    }
}
