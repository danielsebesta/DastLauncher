package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EditPageTest {
    @get:Rule
    val compose = createComposeRule()

    private val resetName =
        ApplicationProvider.getApplicationContext<Context>().getString(R.string.apppopup_reset_name)

    private fun show(allowResetName: Boolean = true) {
        compose.setContent {
            DastLauncherTheme {
                EditPage(
                    request = EditRequest(
                        name = "Maps",
                        placeholder = "Maps",
                        iconLabel = "Maps",
                        profile = ProfileKind.Personal,
                        allowResetName = allowResetName,
                    ),
                    onEvent = {},
                    onCancel = {},
                    icon = { Box(Modifier.size(Sizes.AppIcon).testTag("app-icon")) },
                )
            }
        }
    }

    @Test
    fun theAppShowsItsOwnIconAndNotALetter() {
        show()

        compose.onNodeWithTag("app-icon", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("M", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun aNameThatWasNeverChangedHasNothingToReset() {
        show(allowResetName = false)

        compose.onNodeWithText(resetName).assertDoesNotExist()
    }
}
