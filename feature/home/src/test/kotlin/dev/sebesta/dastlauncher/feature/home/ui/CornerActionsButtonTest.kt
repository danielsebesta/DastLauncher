package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.testing.assertHasContentDescription
import dev.sebesta.dastlauncher.core.testing.assertHasRole
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTarget
import dev.sebesta.dastlauncher.feature.home.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The corner quick-action button itself: one tap, a TalkBack name and a 48 dp target (parity X5). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class CornerActionsButtonTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var clicks = 0

    private fun string(id: Int) = context.getString(id)

    private fun show() {
        compose.setContent {
            DastLauncherTheme {
                CornerActionsButton(onClick = { clicks++ })
            }
        }
    }

    private fun button() = compose.onNodeWithTag(HomeTestTags.CORNER_ACTION_BUTTON)

    @Test
    fun aTapAsksForTheSheet() {
        show()

        button().performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun talkBackReadsQuickActionsAsTheButtonsName() {
        show()

        button()
            .assertHasContentDescription(string(R.string.home_corner_actions))
            .assertHasClickAction()
            .assertHasRole(Role.Button)
    }

    @Test
    fun theButtonMeetsTheMinimumTouchTarget() {
        show()

        button().assertMinTouchTarget()
    }
}
