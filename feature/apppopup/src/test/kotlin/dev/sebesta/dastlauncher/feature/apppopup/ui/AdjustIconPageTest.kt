package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.percentOffset
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.data.icons.LocalIconAdjustment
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
    fun theIconFollowsASliderAndIsSavedWhenTheFingerLifts() {
        val drawn = mutableListOf<IconConversion?>()
        show(icon = { drawn += LocalIconAdjustment.current })
        val size = compose.onNodeWithContentDescription(text(R.string.apppopup_adjust_size))

        size.performTouchInput {
            down(center)
            moveTo(centerRight)
        }
        compose.waitForIdle()
        assertEquals(IconConversion.MAX_GLYPH_SCALE_PERCENT, drawn.last()?.glyphScalePercent)
        assertEquals(IconConversion.NEUTRAL, adjustment)

        size.performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(IconConversion.MAX_GLYPH_SCALE_PERCENT, adjustment.glyphScalePercent)
    }

    @Test
    fun aTouchOnASliderThatMovesNothingSavesNothing() {
        var saves = 0
        compose.setContent {
            DastLauncherTheme {
                AdjustIconPage(adjustment = adjustment, onAdjust = { saves++ }, onCancel = {}, themed = true)
            }
        }

        compose.onNodeWithContentDescription(text(R.string.apppopup_adjust_size)).performTouchInput {
            down(center)
            up()
        }
        compose.waitForIdle()

        assertEquals(0, saves)
    }

    @Test
    fun thePageOpensWithTheIconAsItIsShownElsewhere() {
        val drawn = mutableListOf<IconConversion?>()

        show(icon = { drawn += LocalIconAdjustment.current })
        compose.waitForIdle()

        assertEquals(listOf(null), drawn.distinct())
    }

    @Test
    fun aSwitchRightAfterASliderKeepsWhereTheSliderEnded() {
        val sent = mutableListOf<IconConversion>()
        compose.setContent {
            DastLauncherTheme {
                AdjustIconPage(adjustment = adjustment, onAdjust = { sent += it }, onCancel = {}, themed = true)
            }
        }

        compose.onNodeWithContentDescription(text(R.string.apppopup_adjust_size)).performTouchInput {
            down(center)
            listOf(0.7f, 0.85f, 1f).forEach { moveTo(percentOffset(it, 0.5f)) }
            up()
        }
        compose.runOnIdle { adjustment = sent.first() }
        compose.onNodeWithText(text(R.string.apppopup_adjust_invert)).performClick()
        compose.waitForIdle()

        assertTrue(sent.last().invert)
        assertEquals(IconConversion.MAX_GLYPH_SCALE_PERCENT, sent.last().glyphScalePercent)
    }

    @Test
    fun originalColoursOfferContrastInsteadOfTheGlyphControls() {
        show()

        compose.onNodeWithText(text(R.string.apppopup_adjust_source_colour)).performClick()

        compose.onNodeWithContentDescription(text(R.string.apppopup_adjust_contrast)).assertExists()
        compose.onNodeWithContentDescription(text(R.string.apppopup_adjust_thickness)).assertDoesNotExist()
    }

    @Test
    fun coloursAreAllThereIsToChangeWhenIconsAreNotThemed() {
        show(themed = false)

        compose.onNodeWithContentDescription(text(R.string.apppopup_adjust_contrast)).assertExists()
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

    @Test
    fun theLargeIconIsLeftOutOfTalkBackAndTheSourcesAreOneRadioGroup() {
        show(icon = { LetterIcon(label = "Maps", profile = ProfileKind.Personal) })

        compose.onAllNodesWithText("M").assertCountEquals(0)
        compose.onNodeWithText(text(R.string.apppopup_adjust_source_automatic)).assertHasRole(Role.RadioButton)
            .assertIsSelected()
        compose.onNode(hasContentDescription(text(R.string.apppopup_adjust_size)) and saying("100 %"))
            .assertExists()
    }

    private fun saying(value: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)

    private fun show(themed: Boolean = true, icon: (@Composable () -> Unit)? = null) = compose.setContent {
        DastLauncherTheme {
            AdjustIconPage(
                adjustment = adjustment,
                onAdjust = { adjustment = it },
                onCancel = {},
                themed = themed,
                icon = icon,
            )
        }
    }

    private fun text(id: Int) = context.getString(id)
}
