package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.glance.steps.StepsState
import dev.sebesta.dastlauncher.feature.settings.backup.BackupPreviewData
import dev.sebesta.dastlauncher.feature.settings.backup.BackupScreen
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h2400dp-xhdpi")
internal class SettingsIndexTest {
    @get:Rule
    val composeRule = createComposeRule()

    private class Scene(
        val page: SettingsPage,
        val others: Set<String>,
        val content: @Composable () -> Unit,
        val straysAreExact: Boolean = true,
    )

    private fun settingsScene(
        state: SettingsUiState,
        others: Set<String> = emptySet(),
        straysAreExact: Boolean = true,
    ) = Scene(state.page, others + "Back", { SettingsScreen(state = state, onEvent = {}) }, straysAreExact)

    private val rootRowsWithAPage = setOf(
        "Theme and wallpaper",
        "Icons",
        "Text and language",
        "Home screen",
        "Alphabet rail",
        "Clock and header",
        "Dast Button",
        "Modes",
        "Notifications",
        "Gestures",
        "Search",
        "Backup and reset",
        "About DastLauncher",
    )

    private val scenes = listOf(
        Scene(
            SettingsPage.Root,
            rootRowsWithAPage + "Search settings",
            content = { SettingsScreen(state = SettingsPreviewData.root, onEvent = {}) },
        ),
        settingsScene(SettingsPreviewData.theme),
        settingsScene(SettingsPreviewData.text),
        settingsScene(
            SettingsPreviewData.icons.copy(appearance = AppearanceSettings(materialSymbolsDefault = true)),
            others = setOf("Basic icons", "Themed icons"),
        ),
        settingsScene(SettingsPreviewData.home),
        settingsScene(SettingsPreviewData.rail),
        settingsScene(SettingsPreviewData.glance.withSteps(StepsState(available = true))),
        settingsScene(SettingsPreviewData.dastButton),
        settingsScene(SettingsPreviewData.search),
        settingsScene(SettingsPreviewData.notifications),
        settingsScene(
            SettingsPreviewData.notificationsSummaryOn,
            others = setOf("Dismiss", "Open settings"),
        ),
        settingsScene(SettingsPreviewData.gestures, others = setOf("Turn on")),
        settingsScene(SettingsPreviewData.privacy),
        settingsScene(SettingsPreviewData.about),
        Scene(
            SettingsPage.Backup,
            emptySet(),
            content = { BackupScreen(state = BackupPreviewData.idle, onEvent = {}) },
        ),
    )

    private val isAnchor = SemanticsMatcher("is a setting row") { node -> node.anchorName() != null }

    private fun SemanticsNode.anchorName(): String? {
        val tag = config.getOrNull(SemanticsProperties.TestTag) ?: return null
        return if (tag.startsWith(TAG_PREFIX)) tag.removePrefix(TAG_PREFIX) else null
    }

    @Test
    fun theIndexAndThePagesMatch() {
        var scene by mutableStateOf(scenes.first())
        val titles = mutableMapOf<SearchableSetting, String>()
        composeRule.setContent {
            SettingsPreviewTheme {
                SearchableSetting.entries.forEach { titles[it] = stringResource(it.title) }
                scene.content()
            }
        }

        val found = mutableSetOf<SearchableSetting>()
        scenes.forEach { next ->
            scene = next
            composeRule.waitForIdle()

            val shown = composeRule.onAllNodes(isAnchor, useUnmergedTree = true).fetchSemanticsNodes()
                .map { node -> SearchableSetting.valueOf(checkNotNull(node.anchorName())) }
            val misplaced = shown.filter { it.page != next.page }
            assertEquals("rows of another page on ${next.page}", emptyList<SearchableSetting>(), misplaced)
            shown.forEach { entry ->
                composeRule.onNode(
                    hasText(titles.getValue(entry)) and hasAnyAncestor(hasTestTag(TAG_PREFIX + entry.name)),
                    useUnmergedTree = true,
                ).assertExists("$entry does not show its title")
            }
            found += shown

            val strays = composeRule.onAllNodes(hasClickAction() and !hasAnyAncestor(isAnchor))
                .fetchSemanticsNodes()
                .map { node -> node.spokenName() }
            if (next.straysAreExact) {
                assertEquals("rows missing from the index on ${next.page}", next.others, strays.toSet())
            } else {
                assertTrue(
                    "rows missing from the index on ${next.page}: ${strays.toSet() - next.others}",
                    strays.all { it in next.others },
                )
            }
        }

        val anchored = SearchableSetting.entries.filter { it.page != SettingsPage.Modes }.toSet()
        assertEquals("entries no page shows", emptySet<SearchableSetting>(), anchored - found)
    }

    private fun SemanticsNode.spokenName(): String =
        config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
            ?: config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
            ?: toString()

    @Test
    fun settingsPagesOnlyUseTheirOwnCardGroup() {
        val direct = Regex("""\bSegmentedCard(Group|Row)\s*[({]""")
        val offenders = File("src/main/kotlin").walkTopDown()
            .filter { it.extension == "kt" && it.name != "SettingsCardGroup.kt" }
            .filter { direct.containsMatchIn(it.readText()) }
            .map { it.name }
            .toList()

        assertEquals(emptyList<String>(), offenders)
    }

    private companion object {
        const val TAG_PREFIX = "setting:"
    }
}
