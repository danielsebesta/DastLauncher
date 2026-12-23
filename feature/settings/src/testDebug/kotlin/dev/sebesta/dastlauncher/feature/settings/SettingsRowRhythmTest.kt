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
    fun everyRowKeepsToOneLinePerText() {
        RuntimeEnvironment.setQualifiers("+$language-w360dp-h2400dp-xhdpi")
        var state by mutableStateOf(Pages.first())
        composeRule.setContent { SettingsPreviewTheme { SettingsScreen(state = state, onEvent = {}) } }

        val broken = Pages.flatMap { next ->
            state = next
            composeRule.waitForIdle()
            val texts = composeRule.onAllNodes(hasLayout, useUnmergedTree = true).fetchSemanticsNodes()
                .map { it.layout() }
            assertTrue("no rows on ${next.page}", texts.size > 2)
            texts.filter {
                it.lineCount > 1 || it.isLineEllipsized(it.lineCount - 1) || '\u00b7' in it.layoutInput.text
            }.map {
                "${next.page}: ${it.layoutInput.text}"
            }
        }

        assertEquals(emptyList<String>(), broken)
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

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<String>> = Languages.map { arrayOf(it) }
    }
}
