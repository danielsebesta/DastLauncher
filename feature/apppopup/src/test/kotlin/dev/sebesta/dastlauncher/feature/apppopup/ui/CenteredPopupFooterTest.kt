package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w700dp-h600dp-mdpi")
class CenteredPopupFooterTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun show(contentHeight: Dp, footer: (@Composable () -> Unit)?) {
        compose.setContent {
            DastLauncherTheme {
                Box {
                    CenteredPopup(
                        title = "Test",
                        environment = SheetEnvironment(thumbSide = ThumbSide.Right),
                        onClose = {},
                        onEvent = {},
                        footer = footer,
                    ) {
                        Column(Modifier.height(contentHeight)) { Text("Content") }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun theFooterGetsADividerWhileTheContentOverflowsUnderIt() {
        show(contentHeight = 2_000.dp, footer = { Text("Footer") })

        compose.onNodeWithTag(FOOTER_DIVIDER_TAG).assertExists()
    }

    @Test
    fun noDividerWhenTheContentFits() {
        show(contentHeight = 80.dp, footer = { Text("Footer") })

        compose.onNodeWithTag(FOOTER_DIVIDER_TAG).assertDoesNotExist()
    }

    @Test
    fun noDividerWithoutAFooter() {
        show(contentHeight = 2_000.dp, footer = null)

        compose.onNodeWithTag(FOOTER_DIVIDER_TAG).assertDoesNotExist()
    }
}
