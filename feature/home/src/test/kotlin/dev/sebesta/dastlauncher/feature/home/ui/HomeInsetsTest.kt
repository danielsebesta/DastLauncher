package dev.sebesta.dastlauncher.feature.home.ui

import android.view.View
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class HomeInsetsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var view: View? = null
    private val bottoms = mutableListOf<Int>()

    @Test
    fun theKeyboardDoesNotMoveHome() {
        composeRule.setContent {
            val host = LocalView.current
            val bottom = homeInsets().getBottom(LocalDensity.current)
            SideEffect {
                view = host
                bottoms += bottom
            }
        }
        dispatch(keyboard = 0)
        bottoms.clear()

        dispatch(keyboard = 200)
        dispatch(keyboard = 420)

        assertEquals(emptyList<Int>(), bottoms)
    }

    private fun dispatch(keyboard: Int) {
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, NAVIGATION_BAR))
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, keyboard))
            .build()
        composeRule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(checkNotNull(view), insets) }
        composeRule.waitForIdle()
    }

    private companion object {
        const val NAVIGATION_BAR = 48
    }
}
