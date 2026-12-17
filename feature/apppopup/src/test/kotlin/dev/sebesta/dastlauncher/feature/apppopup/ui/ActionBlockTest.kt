package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.PopupSizes
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Native graphics gives real font metrics, so wrapping behaves as on a device;
// the legacy graphics mode measures every glyph as zero width and never wraps.
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ActionBlockTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val actions = mutableListOf<SheetAction>()
    private var capturedMeasurer: TextMeasurer? = null
    private var capturedLabelStyle: TextStyle? = null

    private fun string(id: Int) = context.getString(id)

    @Composable
    private fun Block(
        fontScale: Float = 1f,
        width: Dp = PopupSizes.MaxWidth,
        firstLabel: String = string(R.string.apppopup_remove_favourite),
    ) {
        val items = listOf(
            ActionItem(SheetAction.RemoveFavourite, firstLabel, Icons.Filled.Favorite),
            ActionItem(SheetAction.AppInfo, string(R.string.apppopup_app_info), Icons.Filled.Info),
            ActionItem(SheetAction.Hide, string(R.string.apppopup_hide), Icons.Filled.MoreVert),
        )
        CompositionLocalProvider(
            LocalDensity provides Density(LocalDensity.current.density, fontScale),
        ) {
            val measurer = rememberTextMeasurer()
            val labelStyle = MaterialTheme.typography.labelMedium
            SideEffect {
                capturedMeasurer = measurer
                capturedLabelStyle = labelStyle
            }
            Box(Modifier.width(width)) {
                ActionBlock(items = items, onAction = { actions += it })
            }
        }
    }

    private fun heightOf(text: String) =
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.height

    private fun onClickLabelOf(text: String): String? {
        val node = compose.onNodeWithText(text).fetchSemanticsNode()
        return node.config[SemanticsActions.OnClick].label
    }

    /**
     * The rendered node's width is its longest line. Re-measuring the full label at that width overflows exactly
     * when the rendered text was ellipsised (its second line was cut at a narrower cell bound), and fits in two
     * lines exactly when it genuinely wrapped.
     */
    private fun assertWrapsOnTwoLinesWithoutEllipsis(label: String) {
        compose.onNodeWithText(label).assertIsDisplayed()
        val nodeWidthPx = compose.onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.width
        val measurer = requireNotNull(capturedMeasurer)
        val style = requireNotNull(capturedLabelStyle)
        val layout = measurer.measure(
            text = label,
            style = style,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = nodeWidthPx.toInt()),
        )
        assertFalse("label ellipsised instead of wrapping: $label", layout.hasVisualOverflow)
        assertEquals("expected two wrapped lines for $label", 2, layout.lineCount)
        val wordsFitUnbroken = label.split(' ').filter { it.isNotBlank() }.all { word ->
            !measurer.measure(
                text = word,
                style = style,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = nodeWidthPx.toInt()),
            ).hasVisualOverflow
        }
        assertTrue("a word of $label broke across lines: $label", wordsFitUnbroken)
    }

    @Test
    fun removeFromFavouritesWrapsOntoTwoLinesInTheGridInsteadOfEllipsising() {
        compose.setContent { DastLauncherTheme { Block() } }

        assertWrapsOnTwoLinesWithoutEllipsis(string(R.string.apppopup_remove_favourite))
    }

    @Test
    fun removeFromFavouritesStillWrapsAtNarrowWidth() {
        compose.setContent { DastLauncherTheme { Block(width = 320.dp) } }

        assertWrapsOnTwoLinesWithoutEllipsis(string(R.string.apppopup_remove_favourite))
    }

    @Test
    fun aLongCzechLabelWrapsInTheGridInsteadOfEllipsising() {
        // Czech for "Remove from favorites": its longest word is as wide as the English one at 1x font scale.
        compose.setContent { DastLauncherTheme { Block(firstLabel = "Odebrat z oblíbených") } }

        assertWrapsOnTwoLinesWithoutEllipsis("Odebrat z oblíbených")
    }

    @Test
    fun actionCellsCarryTheirLabelAsTheClickLabel() {
        compose.setContent { DastLauncherTheme { Block() } }

        assertEquals(
            string(R.string.apppopup_remove_favourite),
            onClickLabelOf(string(R.string.apppopup_remove_favourite)),
        )
        assertEquals(string(R.string.apppopup_app_info), onClickLabelOf(string(R.string.apppopup_app_info)))
    }

    @Test
    fun at200PercentFontScaleTheListRowsWrapAndCarryTheirLabel() {
        // A label long enough to wrap on any width: the US "Remove from favorites" just fits on one line at 200 %.
        val label = string(R.string.apppopup_shortcuts_need_home)
        compose.setContent {
            DastLauncherTheme { Block(fontScale = PopupMetrics.LARGE_FONT_SCALE, firstLabel = label) }
        }

        compose.onNodeWithText(label).assertIsDisplayed()
        assertEquals(label, onClickLabelOf(label))
        val twoLines = heightOf(label)
        val oneLine = heightOf(string(R.string.apppopup_hide))
        assertTrue("expected wrapped list label $twoLines vs single line $oneLine", twoLines > oneLine * 1.4f)
    }

    @Test
    fun theSheetHeaderCarriesOpenAsItsClickLabelWhenItLaunches() {
        compose.setContent {
            DastLauncherTheme {
                SheetHeader(header = HeaderModel(title = "Maps"), onClose = {}, onActivate = {})
            }
        }

        assertEquals(string(R.string.apppopup_open), onClickLabelOf("Maps"))
    }
}
