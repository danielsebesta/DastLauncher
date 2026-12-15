package dev.sebesta.dastlauncher.feature.glance.clockstyle

import android.content.Context
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The clock-style grid: a named radio choice per style, a live preview in each, and a tap that selects. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h2400dp-xhdpi")
internal class ClockStyleGridTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val selections = mutableListOf<GlanceClockStyle>()

    private fun show(selected: GlanceClockStyle = GlanceClockStyle.Default) {
        compose.setContent {
            GlancePreviewTheme {
                ClockStyleGrid(selected = selected, clock = "14:30", onSelect = { selections += it })
            }
        }
    }

    private fun name(style: GlanceClockStyle): String = context.getString(style.labelRes())

    @Test
    fun everyStyleHasItsOwnName() {
        val names = GlanceClockStyle.entries.map(::name)
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun everyStyleIsARadioChoice() {
        show()
        val radio = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
        assertEquals(GlanceClockStyle.entries.size, compose.onAllNodes(radio).fetchSemanticsNodes().size)
    }

    @Test
    fun theSelectedStyleIsMarkedSelected() {
        show(selected = GlanceClockStyle.TonalTwoLine)
        compose.onNodeWithText(name(GlanceClockStyle.TonalTwoLine)).assertIsSelected()
        compose.onNodeWithText(name(GlanceClockStyle.Divider)).assertIsNotSelected()
    }

    @Test
    fun tappingAStyleSelectsIt() {
        show()
        compose.onNodeWithText(name(GlanceClockStyle.SpelledOut)).performClick()
        assertEquals(listOf(GlanceClockStyle.SpelledOut), selections)
    }

    @Test
    fun everyTileIsAtLeastATouchTargetTall() {
        show()
        GlanceClockStyle.entries.forEach { style ->
            compose.onNode(hasText(name(style)).and(SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)))
                .assertHeightIsAtLeast(Sizes.MinTouchTarget)
        }
    }

    @Test
    fun theLivePreviewsAreSilentForTalkBack() {
        show()
        val clockDescriptions = compose.onAllNodes(hasText("14:30")).fetchSemanticsNodes()
        assertEquals(0, clockDescriptions.size)
    }
}
