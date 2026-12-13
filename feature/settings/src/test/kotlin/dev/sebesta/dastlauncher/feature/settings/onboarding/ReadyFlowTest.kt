package dev.sebesta.dastlauncher.feature.settings.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadyFlowTest {
    @Test
    fun startEmptyAndHomeBothFinish() {
        val ready = granted()

        assertEquals(OnboardingStep.Home, ready.on(OnboardingEvent.StartEmpty).step)
        assertTrue(ready.on(OnboardingEvent.StartEmpty).context.role.onboardingFinished)
        assertEquals(OnboardingStep.Home, ready.on(OnboardingEvent.HomePressed).step)
        assertTrue(ready.on(OnboardingEvent.HomePressed).context.role.onboardingFinished)
    }

    @Test
    fun pickFavouritesIsAStepThenHome() {
        val picking = granted().on(OnboardingEvent.PickFavourites)

        assertEquals(OnboardingStep.PickFavourites, picking.step)
        assertTrue(picking.stringIds.isEmpty())
        val home = picking.on(OnboardingEvent.FavouritesFinished)
        assertEquals(OnboardingStep.Home, home.step)
        assertTrue(home.context.role.onboardingFinished)
    }

    @Test
    fun restoreCanBeCancelledBackToReady() {
        val restore = granted().on(OnboardingEvent.RestoreFromBackup)

        assertEquals(OnboardingStep.RestoreBackup, restore.step)
        assertTrue(restore.stringIds.isEmpty())
        val ready = restore.on(OnboardingEvent.ImportCancelled)
        assertEquals(OnboardingStep.Ready, ready.step)
        assertFalse(ready.context.role.onboardingFinished)
        val home = restore.on(OnboardingEvent.HomePressed)
        assertEquals(OnboardingStep.Home, home.step)
        assertTrue(home.context.role.onboardingFinished)
        assertEquals(OnboardingStep.Home, restore.on(OnboardingEvent.ImportFinished).step)
    }

    @Test
    fun filePickerKeepsTheRestoreStep() {
        val picker = granted().on(OnboardingEvent.RestoreFromBackup).on(OnboardingEvent.OpenFilePicker)

        assertEquals(OnboardingStep.FilePicker, picker.step)
        assertEquals(picker, picker.on(OnboardingEvent.HomePressed))
        assertEquals(OnboardingStep.RestoreBackup, picker.on(OnboardingEvent.FilePickerFinished).step)
    }

    @Test
    fun transferredDataOpensReadyAndDropsTheStoredFinishFlag() {
        val ready = started(
            entry = OnboardingEntry.Home,
            transferredDataFound = true,
            onboardingFinished = true,
            holdsHomeRole = false,
        )

        assertEquals(OnboardingStep.Ready, ready.step)
        assertEquals(readyCopy, ready.stringIds)
        assertTrue(ready.context.discardTransferredData)
        assertFalse(ready.context.role.onboardingFinished)
        val cancelled = ready.on(OnboardingEvent.RestoreFromBackup).on(OnboardingEvent.ImportCancelled)
        assertTrue(cancelled.context.discardTransferredData)
        val startedEmpty = ready.on(OnboardingEvent.StartEmpty)
        assertEquals(OnboardingStep.Browsing, startedEmpty.step)
        assertTrue(startedEmpty.context.role.onboardingFinished)
        assertFalse(startedEmpty.context.discardTransferredData)
    }

    @Test
    fun firstStartAsHomeOpensReadyOnce() {
        val ready = started(entry = OnboardingEntry.Home, holdsHomeRole = true)

        assertEquals(OnboardingStep.Ready, ready.step)
        assertFalse(ready.context.discardTransferredData)
        val done = ready.on(OnboardingEvent.StartEmpty)
        assertTrue(done.context.role.onboardingFinished)
        val again = started(entry = OnboardingEntry.Home, holdsHomeRole = true, onboardingFinished = true)
        assertEquals(OnboardingStep.Home, again.step)
    }

    @Test
    fun resetDoesNotBringOnboardingBack() {
        val done = started()
            .on(OnboardingEvent.ChooseThumbSide(ThumbSide.Left))
            .askForHome()
            .roleReturned(holdsHomeRole = true)
            .on(OnboardingEvent.StartEmpty)
        val reset = done.on(OnboardingEvent.SettingsReset)

        assertEquals(ThumbSide.Left, done.context.thumbSide)
        assertEquals(ThumbSide.Right, reset.context.thumbSide)
        assertEquals(OnboardingStep.Home, reset.step)
        assertTrue(reset.context.role.onboardingFinished)
    }

    @Test
    fun readyOffersTheThreeNamedChoices() {
        assertEquals(readyCopy, granted().stringIds)
    }

    private fun granted(): OnboardingState = started().askForHome().roleReturned(holdsHomeRole = true)
}
