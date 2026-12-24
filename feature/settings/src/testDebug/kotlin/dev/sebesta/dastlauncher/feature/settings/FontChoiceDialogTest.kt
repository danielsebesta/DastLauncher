package dev.sebesta.dastlauncher.feature.settings

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.launcherFontFamily
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.ui.FontChoiceDialog
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FontChoiceDialogTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun everyFontIsWrittenInItsOwnTypeface() {
        compose.setContent {
            DastLauncherTheme {
                FontChoiceDialog(
                    appearance = AppearanceSettings(),
                    onSelect = {},
                    onAddFile = {},
                    onRemoveFile = {},
                    onDismiss = {},
                )
            }
        }

        assertEquals(launcherFontFamily(LauncherFont.Allo), familyOf(R.string.settings_font_bundled))
        assertEquals(
            launcherFontFamily(LauncherFont.PlusJakartaSans),
            familyOf(R.string.settings_font_plus_jakarta_sans),
        )
        assertEquals(FontFamily.Default, familyOf(R.string.settings_system_font_title))
    }

    private fun familyOf(label: Int): FontFamily? {
        val results = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(context.getString(label), useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single().layoutInput.style.fontFamily
    }
}
