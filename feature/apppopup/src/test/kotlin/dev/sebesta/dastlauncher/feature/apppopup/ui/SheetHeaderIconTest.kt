package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupScreen
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.apppopup.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Folder members draw the host's real icon (app-popup rule 36), and headers that are not about one app or shortcut
 * carry no letter avatar: a picker titled "Folder" must not show an "F".
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w700dp-h900dp-mdpi")
class SheetHeaderIconTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val members = listOf("Calendar", "Clock", "Camera").map { name ->
        FolderMember(id = name, name = name, kind = FolderMember.Kind.App, profile = ProfileKind.Personal)
    }

    private fun showFolder(memberIcon: (@Composable (FolderMember) -> Unit)?) {
        compose.setContent {
            DastLauncherTheme {
                Box {
                    AppPopupScreen(
                        state = AppPopupUiState(PopupPage.Folder(FolderSheetContent("1", "Work", members))),
                        onEvent = {},
                        memberIcon = memberIcon,
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun eachFolderMemberDrawsTheIconTheHostGives() {
        showFolder { member -> Box(Modifier.size(Sizes.AppIcon).testTag("icon:${member.id}")) }

        for (member in members) compose.onNodeWithTag("icon:${member.id}", useUnmergedTree = true).assertExists()
        compose.onAllNodesWithText("C").assertCountEquals(0)
    }

    @Test
    fun theFolderHeaderShowsNoInitialOfTheFolderName() {
        showFolder { member -> Box(Modifier.size(Sizes.AppIcon).testTag("icon:${member.id}")) }

        compose.onNodeWithText("Work").assertExists()
        compose.onNodeWithText("W").assertDoesNotExist()
    }

    @Test
    fun withoutAHostIconAMemberStillHasItsLetterStandIn() {
        showFolder(memberIcon = null)

        compose.onAllNodesWithText("C").assertCountEquals(members.size)
    }

    @Test
    fun theFolderPickerHeaderHasNoLetterAvatar() {
        compose.setContent {
            DastLauncherTheme {
                FolderPickerPage(
                    folders = listOf(FolderSummary(id = "travel", name = "Travel", containsTarget = true)),
                    onMembership = { _, _ -> },
                    onNewFolder = {},
                    onCancel = {},
                )
            }
        }

        assertNoInitial(context.getString(R.string.apppopup_folder))
    }

    @Test
    fun theNewFolderHeaderHasNoLetterAvatar() {
        compose.setContent {
            DastLauncherTheme { NewFolderPage(onCreate = {}, onCancel = {}) }
        }

        assertNoInitial(context.getString(R.string.apppopup_new_folder))
    }

    private fun assertNoInitial(title: String) {
        compose.onNodeWithText(title).assertExists()
        compose.onNodeWithText(title.first().uppercase()).assertDoesNotExist()
    }
}
