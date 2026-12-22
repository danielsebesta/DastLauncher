package dev.sebesta.dastlauncher.feature.settings.whatsnew

import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.feature.settings.FakeAppVersionSource
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.FakeOnboardingPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WhatsNewViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val seen = FakeSeenChangelog(version = 5)
    private val notes = mapOf(5 to "Old", 6 to "## New\n- Six", 7 to "## New\n- Seven")

    @Test
    fun anUpdateShowsItsNotesUntilTheyAreClosed() = runTest {
        val viewModel = viewModel(current = 6)

        viewModel.showAfterUpdate()
        advanceUntilIdle()

        assertEquals("0.1.6", viewModel.state.value?.versionName)
        assertEquals(ChangelogMarkdown.parse("## New\n- Six"), viewModel.state.value?.latest)
        assertEquals("open notes are not seen yet", 5, seen.version)

        viewModel.close()
        advanceUntilIdle()

        assertNull(viewModel.state.value)
        assertEquals(6, seen.version)
    }

    @Test
    fun closedNotesDoNotComeBack() = runTest {
        val viewModel = viewModel(current = 6)
        viewModel.showAfterUpdate()
        advanceUntilIdle()
        viewModel.close()
        advanceUntilIdle()

        viewModel.showAfterUpdate()
        advanceUntilIdle()

        assertNull(viewModel.state.value)
    }

    @Test
    fun severalSkippedVersionsAreSummedUp() = runTest {
        val viewModel = viewModel(current = 7)

        viewModel.showAfterUpdate()
        advanceUntilIdle()

        assertEquals(ChangelogMarkdown.parse("## New\n- Seven"), viewModel.state.value?.latest)
        assertEquals(ChangelogMarkdown.parse("## New\n- Six"), viewModel.state.value?.earlier)
    }

    @Test
    fun aVersionWithoutNotesIsMarkedSeenQuietly() = runTest {
        val viewModel = viewModel(current = 8, texts = mapOf(5 to "Old", 8 to "  \n"))

        viewModel.showAfterUpdate()
        advanceUntilIdle()

        assertNull(viewModel.state.value)
        assertEquals(8, seen.version)
    }

    @Test
    fun nothingIsShownBeforeTheSetupGuideEnds() = runTest {
        seen.version = null
        val viewModel = viewModel(current = 6, setupFinished = false)

        viewModel.showAfterUpdate()
        advanceUntilIdle()

        assertNull(viewModel.state.value)
        assertNull(seen.version)
    }

    @Test
    fun aboutShowsEveryVersionUpToTheInstalledOne() = runTest {
        seen.version = 6
        val viewModel = viewModel(current = 6)

        viewModel.showAll()
        advanceUntilIdle()

        assertEquals(ChangelogMarkdown.parse("## New\n- Six"), viewModel.state.value?.latest)
        assertEquals(ChangelogMarkdown.parse("Old"), viewModel.state.value?.earlier)
    }

    @Test
    fun aboutOpensEvenWithoutAnyNotes() = runTest {
        val viewModel = viewModel(current = 6, texts = emptyMap())

        viewModel.showAll()
        advanceUntilIdle()

        assertEquals(WhatsNewState("0.1.6"), viewModel.state.value)
    }

    private fun viewModel(current: Int, texts: Map<Int, String> = notes, setupFinished: Boolean = true) =
        WhatsNewViewModel(
            source = FakeChangelogSource(texts),
            seen = seen,
            version = FakeAppVersionSource("0.1.$current", current),
            onboarding = FakeOnboardingPreferences(finished = setupFinished),
        )
}
