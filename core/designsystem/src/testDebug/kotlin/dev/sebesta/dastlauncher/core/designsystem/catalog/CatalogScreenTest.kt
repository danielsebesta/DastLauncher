package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class CatalogScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsTheFirstSpecimenInLightAndDark() {
        composeRule.setContent { CatalogScreen() }

        composeRule.onNodeWithText(ComponentSpecimens.first().name).assertIsDisplayed()
        assertEquals(2, composeRule.onAllNodesWithText("Calendar").fetchSemanticsNodes().size)
    }

    @Test
    fun everySpecimenHasADistinctName() {
        assertEquals(ComponentSpecimens.size, ComponentSpecimens.map { it.name }.toSet().size)
    }
}
