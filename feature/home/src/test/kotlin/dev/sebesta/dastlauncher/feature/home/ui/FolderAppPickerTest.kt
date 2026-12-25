package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.appSections
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.feature.apppopup.R as PopupR

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xxhdpi")
class FolderAppPickerTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val events = mutableListOf<HomeEvent>()
    private val member = PreviewData.apps.first { it.label == "Maps" }
    private val other = PreviewData.apps.first { it.label == "Music" }

    private fun openPicker() {
        compose.setContent {
            DastLauncherTheme(reducedMotion = true) {
                HomeFolderSheet(
                    content = FolderSheetContent(
                        folderId = "1",
                        name = "Travel",
                        members = listOf(
                            FolderMember(rowId(member.id), member.label, FolderMember.Kind.App, ProfileKind.Personal),
                        ),
                    ),
                    thumbSide = ThumbSide.Right,
                    onEvent = events::add,
                    apps = PreviewData.homeSections.appSections(),
                )
            }
        }
        listOf(PopupR.string.apppopup_edit_members, PopupR.string.apppopup_add_apps).forEach { step ->
            compose.onNodeWithText(context.getString(step)).performScrollTo().performClick()
            compose.waitForIdle()
        }
    }

    @Test
    fun theAppsOfTheFolderAreTickedAndAnotherOneCanBeAdded() {
        openPicker()

        compose.onNodeWithTag(HomeTestTags.APP_PICKER).performScrollToNode(row(member.label))
        compose.onNode(row(member.label)).assertIsOn()
        compose.onNodeWithTag(HomeTestTags.APP_PICKER).performScrollToNode(row(other.label))
        compose.onNode(row(other.label)).assertIsOff().performClick()
        compose.waitForIdle()

        val added = AppPopupEvent.CandidateMembership(rowId(other.id), member = true)
        assertTrue(HomeFolderEvent.Sheet(added) in events)
    }

    private fun row(label: String) = isToggleable() and hasText(label)
}
