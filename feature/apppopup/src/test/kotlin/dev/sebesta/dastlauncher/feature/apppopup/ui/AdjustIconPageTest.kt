package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversionSource
import dev.sebesta.dastlauncher.feature.apppopup.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h1200dp-xxhdpi")
class AdjustIconPageTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private var adjustment by mutableStateOf(IconConversion.NEUTRAL)

    @Test
    fun everyChangeIsReportedAtOnceAndAddsUp() {
        show()

        compose.onNodeWithText(text(R.string.apppopup_adjust_invert)).performClick()
        compose.onNodeWithText(text(R.string.apppopup_adjust_source_whole)).performClick()
        compose.onNodeWithContentDescription(text(R.string.apppopup_adjust_size))
            .performSemanticsAction(SemanticsActions.SetProgress) { it(130f) }
        compose.waitForIdle()

        assertTrue(adjustment.invert)
        assertEquals(IconConversionSource.ComposedIcon, adjustment.source)
        assertEquals(130, adjustment.glyphScalePercent)
    }

    @Test
    fun originalColoursOfferContrastInsteadOfTheGlyphControls() {
        show()

        compose.onNodeWithText(text(R.string.apppopup_adjust_source_colour)).performClick()

        compose.onNodeWithText(text(R.string.apppopup_adjust_contrast)).assertExists()
        compose.onNodeWithText(text(R.string.apppopup_adjust_thickness)).assertDoesNotExist()
    }

    @Test
    fun coloursAreAllThereIsToChangeWhenIconsAreNotThemed() {
        show(themed = false)

        compose.onNodeWithText(text(R.string.apppopup_adjust_contrast)).assertExists()
        compose.onNodeWithText(text(R.string.apppopup_adjust_source_whole)).assertDoesNotExist()
    }

    @Test
    fun resetTakesEveryChangeBack() {
        show()
        val reset = compose.onNodeWithText(text(R.string.apppopup_reset_icon))
        reset.assertIsNotEnabled()

        compose.onNodeWithText(text(R.string.apppopup_adjust_invert)).performClick()
        reset.performClick()

        assertEquals(IconConversion.NEUTRAL, adjustment)
    }

    private fun show(themed: Boolean = true) = compose.setContent {
        DastLauncherTheme {
            AdjustIconPage(adjustment = adjustment, onAdjust = { adjustment = it }, onCancel = {}, themed = themed)
        }
    }

    private fun text(id: Int) = context.getString(id)
}
