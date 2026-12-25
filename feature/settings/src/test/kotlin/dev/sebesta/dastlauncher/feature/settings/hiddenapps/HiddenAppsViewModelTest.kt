package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeAppIndexRepository
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeLibraryStore
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.entry
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.readyIndex
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

internal class HiddenAppsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val library = RecordingLibraryStore()

    private val banking = entry("com.example.banking", "Banking").copy(hiddenLevel = HiddenLevel.Never)
    private val mail = entry("com.example.mail", "Mail", serial = WORK_SERIAL, kind = ProfileKind.Work)
        .copy(hiddenLevel = HiddenLevel.SearchOnly)
    private val diary = entry("com.example.diary", "Diary", serial = PRIVATE_SERIAL, kind = ProfileKind.Private)
        .copy(hiddenLevel = HiddenLevel.Never)
    private val launcher = entry(
        "com.example.launcher",
        "Launcher",
    ).copy(hiddenLevel = HiddenLevel.Never, isSelf = true)
    private val shown = entry("com.example.maps", "Maps")

    private fun viewModel() = HiddenAppsViewModel(
        appIndex = FakeAppIndexRepository(readyIndex(banking, diary, launcher, mail, shown)),
        library = library,
    )

    @Test
    fun listsEveryHiddenPersonalAndWorkAppButNeverPrivateSpaceOrItself() = runTest {
        viewModel().uiState.test {
            val state = awaitItem().takeIf { it.isLoaded } ?: awaitItem()

            assertEquals(listOf("Banking", "Mail"), state.apps.map { it.label })
            assertEquals(listOf(HiddenLevel.Never, HiddenLevel.SearchOnly), state.apps.map { it.level })
            assertEquals(listOf(false, true), state.apps.map { it.isWork })
        }
    }

    @Test
    fun unhidingWritesTheLevelAndOffersUndo() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            val item = (awaitItem().takeIf { it.isLoaded } ?: awaitItem()).apps.first()

            viewModel.onEvent(HiddenAppsEvent.LevelChosen(item, HiddenLevel.Shown))

            val notice = awaitItem().notice
            assertEquals(HiddenAppsNotice(item, HiddenLevel.Shown), notice)
            assertEquals(listOf(bankingKey to StoredHiddenLevel.Shown), library.writes)

            viewModel.onEvent(HiddenAppsEvent.UndoRequested(checkNotNull(notice)))
            viewModel.onEvent(HiddenAppsEvent.NoticeShown)

            assertNull(awaitItem().notice)
            assertEquals(bankingKey to StoredHiddenLevel.Never, library.writes.last())
        }
    }

    @Test
    fun choosingTheSameLevelWritesNothing() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            val item = (awaitItem().takeIf { it.isLoaded } ?: awaitItem()).apps.first()

            viewModel.onEvent(HiddenAppsEvent.LevelChosen(item, HiddenLevel.Never))

            expectNoEvents()
            assertEquals(emptyList<Pair<AppKey, StoredHiddenLevel>>(), library.writes)
        }
    }

    private class RecordingLibraryStore(base: LibraryStore = FakeLibraryStore()) : LibraryStore by base {
        val writes = mutableListOf<Pair<AppKey, StoredHiddenLevel>>()

        override suspend fun setHiddenLevel(key: AppKey, level: StoredHiddenLevel): Boolean {
            writes += key to level
            return true
        }
    }

    private companion object {
        const val WORK_SERIAL = 10L
        const val PRIVATE_SERIAL = 11L
        val bankingKey = AppKey("com.example.banking", "com.example.banking.Main", StoredProfileKind.Personal)
    }
}
