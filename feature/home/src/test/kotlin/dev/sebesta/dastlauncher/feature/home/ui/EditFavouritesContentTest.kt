package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The Edit favourites body: one row per favourite, arrows that move it, and Done. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class EditFavouritesContentTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val moves = mutableListOf<Pair<Int, Int>>()
    private var done = 0

    private fun show() {
        compose.setContent {
            DastLauncherTheme {
                EditFavouritesContent(
                    favourites = listOf(
                        HomeFavourite.App(PreviewData.entry("Phone", "P")),
                        HomeFavourite.App(PreviewData.entry("Camera", "C")),
                    ),
                    onMove = { from, to -> moves += from to to },
                    onDone = { done++ },
                )
            }
        }
    }

    @Test
    fun theSecondRowMovesUpFromIndexOneToZero() {
        show()

        compose.onAllNodesWithContentDescription(context.getString(R.string.home_app_action_move_up))[1].performClick()

        assertEquals(listOf(1 to 0), moves)
    }

    @Test
    fun theFirstRowMovesDownFromIndexZeroToOne() {
        show()

        compose.onAllNodesWithContentDescription(
            context.getString(R.string.home_app_action_move_down),
        )[0].performClick()

        assertEquals(listOf(0 to 1), moves)
    }

    @Test
    fun doneLeavesTheMode() {
        show()

        compose.onNodeWithText(context.getString(R.string.home_edit_favourites_done)).performClick()

        assertEquals(1, done)
    }
}
