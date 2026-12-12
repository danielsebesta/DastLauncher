package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import org.junit.Assert.assertEquals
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

    private fun string(id: Int) = context.getString(id)

    @Composable
    private fun Block(fontScale: Float = 1f, width: Dp = PopupMetrics.RowPopupMaxWidth) {
        val items = listOf(
            ActionItem(SheetAction.RemoveFavourite, string(R.string.apppopup_remove_favourite), Icons.Filled.Favorite),
            ActionItem(SheetAction.AppInfo, string(R.string.apppopup_app_info), Icons.Filled.Info),
            ActionItem(SheetAction.Hide, string(R.string.apppopup_hide), Icons.Filled.MoreVert),
        )
        CompositionLocalProvider(
            LocalDensity provides Density(LocalDensity.current.density, fontScale),
        ) {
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

    @Test
    fun removeFromFavouritesWrapsOntoTwoLinesInTheGridInsteadOfEllipsising() {
        compose.setContent { DastLauncherTheme { Block() } }

        val label = string(R.string.apppopup_remove_favourite)
        compose.onNodeWithText(label).assertIsDisplayed()
        val twoLines = heightOf(label)
        val oneLine = heightOf(string(R.string.apppopup_hide))
        // A single ellipsised line is about one line tall; two wrapped lines are near double.
        assertTrue("expected wrapped label height $twoLines, single line $oneLine", twoLines > oneLine * 1.4f)
        assertTrue("expected label within two lines, one line $oneLine, got $twoLines", twoLines < oneLine * 2.6f)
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
        compose.setContent { DastLauncherTheme { Block(fontScale = PopupMetrics.LARGE_FONT_SCALE) } }

        val label = string(R.string.apppopup_remove_favourite)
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
