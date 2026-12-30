package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.coverage.IconPackCoverage
import dev.sebesta.dastlauncher.data.icons.coverage.IconPackCoverageSource
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementCatalog
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementPack
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementTarget
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacements
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.entry
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.readyIndex
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class IconCoverageViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()
    private val mail = entry("org.mail", "Mail")
    private val work = entry("org.mail", "Work mail", serial = 10, kind = ProfileKind.Work)
    private val privateApp = entry("org.private", "Private", serial = 11, kind = ProfileKind.Private)
    private val hidden = entry("org.hidden", "Hidden").copy(hiddenLevel = HiddenLevel.SearchOnly)
    private val index = FakeAppIndexRepository(readyIndex(mail, work, privateApp, hidden))
    private val icons = Icons()
    private val viewModel by lazy { IconCoverageViewModel(index, icons, icons, icons, main.testDispatcher) }

    @Test
    fun privateHiddenPausedArchivedAndLauncherEntriesNeverReachThePicker() = runTest {
        val unavailable = listOf(
            privateApp,
            hidden,
            mail.copy(isProfilePaused = true),
            mail.copy(isArchived = true),
            mail.copy(isSelf = true),
        )
        assertEquals(emptyList<UncoveredApp>(), unavailable.packIconCandidates())
        val app = openPicker()
        assertEquals(listOf(mail.id, work.id), icons.targets.map { it.id })
        assertEquals(work.id, app.id)
        viewModel.onEvent(IconCoverageEvent.PickerDismissed)
    }

    @Test
    fun selectingAnIconRemovesOnlyTheMatchingProfileAndUndoRestoresIt() = runTest {
        val app = openPicker()
        viewModel.onEvent(IconCoverageEvent.ReplacementChosen(app, icons.mailIcon))
        runCurrent()
        val state = viewModel.uiState.value
        assertEquals(listOf(mail.id), state.apps.map { it.id })
        assertNull(state.picker)
        assertEquals(mapOf(work.id to icons.mailIcon.toChoice()), icons.choices.value)

        viewModel.onEvent(IconCoverageEvent.UndoRequested(requireNotNull(state.notice)))
        runCurrent()
        assertEquals(listOf(mail.id, work.id), viewModel.uiState.value.apps.map { it.id })
    }

    @Test
    fun anUnavailableIndexClosesThePickerAndDoesNotClaimCompleteCoverage() = runTest {
        openPicker()
        index.current.value = readyIndex().copy(status = AppIndexStatus.Unavailable)
        runCurrent()
        assertEquals(true, viewModel.uiState.value.indexUnavailable)
        assertNull(viewModel.uiState.value.picker)
        index.current.value = readyIndex(mail)
        runCurrent()
        assertEquals(false, viewModel.uiState.value.indexUnavailable)
        assertEquals(listOf(mail.id), viewModel.uiState.value.apps.map { it.id })
    }

    @Test
    fun stalePickerCannotWriteAfterAnAppIsHidden() = runTest {
        val app = openPicker()
        index.current.value = readyIndex(mail, work.copy(hiddenLevel = HiddenLevel.Never))
        runCurrent()
        assertNull(viewModel.uiState.value.picker)
        viewModel.onEvent(IconCoverageEvent.ReplacementChosen(app, icons.mailIcon))
        runCurrent()
        assertEquals(0, icons.choices.value.size)
    }

    @Test
    fun searchMatchesTheAppNameAndHidesSuggestions() = runTest {
        openPicker()
        viewModel.onEvent(IconCoverageEvent.QueryChanged("postovni"))
        runCurrent()
        val section = requireNotNull(viewModel.uiState.value.picker).sections.single()
        assertEquals("Outline", section.packLabel)
        assertEquals(listOf(icons.mailIcon), section.icons)
        viewModel.onEvent(IconCoverageEvent.PickerDismissed)
    }

    private fun TestScope.openPicker(): UncoveredApp {
        backgroundScope.launch { viewModel.uiState.collect() }
        runCurrent()
        val app = viewModel.uiState.value.apps.single { it.isWork }
        viewModel.onEvent(IconCoverageEvent.AppChosen(app))
        runCurrent()
        assertEquals(2, requireNotNull(viewModel.uiState.value.picker).sections.size)
        return app
    }

    private class Icons : IconPackCoverageSource, IconReplacementCatalog, PerAppIconChoiceRepository {
        override val choices = MutableStateFlow<Map<AppEntryId, PerAppIconChoice>>(emptyMap())
        val mailIcon = IconPickerItem.PackDrawable("org.pack", "letter", false, "Letter", listOf("Poštovní"))
        var targets = emptyList<IconReplacementTarget>()

        override fun coverageOf(apps: Flow<List<AppEntryId>>) = combine(apps, choices) { ids, selected ->
            IconPackCoverage(true, ids.toSet() - selected.keys)
        }

        override suspend fun replacementsFor(
            target: IconReplacementTarget,
            listedApps: List<IconReplacementTarget>,
        ): IconReplacements {
            targets = listedApps
            val pack = IconReplacementPack("org.pack", "Outline", listOf(mailIcon))
            return IconReplacements(listOf(mailIcon), listOf(pack))
        }

        override suspend fun image(icon: IconPickerItem.PackDrawable, sizePx: Int, shape: AppIconShape) = null

        override suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice): Boolean {
            choices.value += id to choice
            return true
        }

        override suspend fun clearChoice(id: AppEntryId) {
            choices.value -= id
        }
    }
}
