package dev.sebesta.dastlauncher.core.designsystem.component

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class NotificationCountBadgeTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun successiveChangesAnnounceOnlyTheCurrentCountAndSettleOnTheLatestLabel() {
        val count = mutableIntStateOf(8)
        composeRule.setContent { BadgeInTheme(count = count.intValue) }
        composeRule.mainClock.autoAdvance = false
        composeRule.runOnIdle { count.intValue = 9 }
        composeRule.mainClock.advanceTimeBy(48)
        composeRule.runOnIdle { count.intValue = 10 }
        composeRule.mainClock.advanceTimeByFrame()
        val description = context.resources.getQuantityString(R.plurals.designsystem_notification_count, 10, 10)
        composeRule.onNodeWithContentDescription(description).assertExists()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("8", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithText("9", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithText("10", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun normalCountExposesPluralDescriptionAndDigits() {
        composeRule.setContent { BadgeInTheme(count = 3) }

        val description =
            context.resources.getQuantityString(R.plurals.designsystem_notification_count, 3, 3)
        composeRule.onNodeWithContentDescription(description).assertIsDisplayed()
        composeRule.onNodeWithText("3", useUnmergedTree = true).assertExists()
    }

    @Test
    fun overCapExposesMoreThanDescriptionAndCappedVisibleText() {
        composeRule.setContent { BadgeInTheme(count = 99, exceedsCap = true) }

        val description =
            context.resources.getQuantityString(
                R.plurals.designsystem_notification_count_over_cap,
                99,
                "99",
            )
        assertEquals("More than 99 notifications", description)
        composeRule.onNodeWithContentDescription(description).assertIsDisplayed()
        composeRule.onNodeWithText("99+", useUnmergedTree = true).assertExists()
        assertEquals("99+", context.getString(R.string.designsystem_notification_count_capped, "99"))
    }

    @Test
    fun easternArabicLocaleRendersLocalizedDigitsNotAscii() {
        val locale = Locale.forLanguageTag("ar-EG")
        val expected = formatNotificationCount(3, locale)
        assertEquals("٣", expected)
        assertFalse(expected.contains('3'))

        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current)
            configuration.setLocale(locale)
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                BadgeInTheme(count = 3)
            }
        }

        composeRule.onNodeWithText(expected, useUnmergedTree = true).assertExists()
        composeRule.onAllNodesWithText("3", useUnmergedTree = true).fetchSemanticsNodes().let { nodes ->
            assertEquals(0, nodes.size)
        }
    }

    @Test
    fun formatNotificationCountUsesLocaleDigitsWithoutGrouping() {
        val arabic = Locale.forLanguageTag("ar-EG")
        assertEquals("٩٩", formatNotificationCount(99, arabic))
        assertEquals("١٢٣", formatNotificationCount(123, arabic))
        assertEquals("123", formatNotificationCount(123, Locale.ENGLISH))
        assertEquals("123", formatNotificationCount(123, Locale.forLanguageTag("cs-CZ")))
    }

    @Composable
    private fun BadgeInTheme(count: Int, exceedsCap: Boolean = false) {
        DastLauncherTheme {
            NotificationCountBadge(count = count, exceedsCap = exceedsCap)
        }
    }
}
