package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal abstract class SettingsScreenTestBase {
    @get:Rule
    val composeRule = createComposeRule()

    protected val events = mutableListOf<SettingsEvent>()

    protected fun show(state: SettingsUiState = SettingsPreviewData.root) {
        composeRule.setContent { SettingsPreviewTheme { SettingsScreen(state = state, onEvent = { events += it }) } }
    }
}
