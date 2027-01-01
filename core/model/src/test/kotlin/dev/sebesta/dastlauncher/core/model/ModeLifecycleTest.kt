package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModeLifecycleTest {
    private val work = LauncherMode(
        id = "work",
        name = "Work",
        schedule = ModeSchedule(days = setOf(1, 2, 3, 4, 5), startMinute = 9 * 60, endMinute = 17 * 60),
        nfcTagId = "tag-work",
    )
    private val evening = LauncherMode(id = "evening", name = "Evening", nfcTagId = "tag-evening")
    private val plain = LauncherMode(id = "plain", name = "Plain")
    private val modes = listOf(work, evening, plain)

    private fun step(
        state: ModeLifecycleState,
        event: ModeLifecycleEvent,
        manualModeId: String? = null,
        minute: Int = 8 * 60,
        modeList: List<LauncherMode> = modes,
    ): ModeLifecycleTransition = ModeLifecycle.transition(state, event, modeList, manualModeId, day = 1, minute)

    private fun foregrounded(): ModeLifecycleState =
        step(ModeLifecycleState(), ModeLifecycleEvent.Foregrounded).state

    @Test
    fun `returning home reschedules the alarm and a background tag is ignored`() {
        val started = step(ModeLifecycleState(), ModeLifecycleEvent.Foregrounded)
        assertTrue(started.rescheduleAlarm)

        val stopped = step(started.state, ModeLifecycleEvent.Backgrounded)
        assertFalse(stopped.rescheduleAlarm)

        val ignored = step(
            stopped.state,
            ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000),
        )
        assertEquals(stopped.state, ignored.state)
        assertNull(ignored.active.mode)
    }

    @Test
    fun `held tag is not a second tap, deliberate second tap returns to automatic`() {
        var state = foregrounded()
        val tap = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000))
        assertEquals("work", tap.active.mode?.id)
        assertEquals(ModeActivation.Nfc, tap.active.activation)
        assertFalse(tap.rescheduleAlarm)
        state = tap.state

        for (atMs in listOf(10_400L, 11_000L, 11_499L)) {
            val held = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs))
            assertEquals("held at $atMs", state, held.state)
            assertEquals("work", held.active.mode?.id)
        }

        val second = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 11_500))
        assertNull(second.active.mode)
        assertNull(second.state.nfcActiveModeId)
    }

    @Test
    fun `a different tag inside the window is a real tap`() {
        var state = foregrounded()
        state = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000)).state
        val other = step(state, ModeLifecycleEvent.TagDiscovered("tag-evening", atMs = 10_300))
        assertEquals("evening", other.active.mode?.id)
        assertEquals(ModeActivation.Nfc, other.active.activation)
    }

    @Test
    fun `an unknown tag and its held repeats change no mode`() {
        val unknown = step(foregrounded(), ModeLifecycleEvent.TagDiscovered("tag-other", atMs = 10_000))
        assertNull(unknown.active.mode)
        val held = step(unknown.state, ModeLifecycleEvent.TagDiscovered("tag-other", atMs = 10_800))
        assertEquals(unknown.state, held.state)
        assertNull(held.active.mode)
    }

    @Test
    fun `manual pin beats nfc and unpinning never resurrects the nfc activation`() {
        var state = foregrounded()
        state = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000)).state
        val pinned = step(state, ModeLifecycleEvent.ModesOrPinChanged, manualModeId = "plain")
        assertEquals("plain", pinned.active.mode?.id)
        assertEquals(ModeActivation.Manual, pinned.active.activation)
        assertNull(pinned.state.nfcActiveModeId)
        state = pinned.state

        val tap = step(
            state,
            ModeLifecycleEvent.TagDiscovered("tag-evening", atMs = 20_000),
            manualModeId = "plain",
        )
        assertEquals("plain", tap.active.mode?.id)

        val unpinned = step(tap.state, ModeLifecycleEvent.ModesOrPinChanged, manualModeId = null)
        assertNull(unpinned.active.mode)
        assertNull(unpinned.state.nfcActiveModeId)
    }

    @Test
    fun `process restart and reboot never resurrect an nfc pin`() {
        val tapped = step(foregrounded(), ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000))
        assertEquals("work", tapped.active.mode?.id)

        val restarted = step(ModeLifecycleState(), ModeLifecycleEvent.Foregrounded)
        assertNull(restarted.state.nfcActiveModeId)
        assertNull(restarted.active.mode)

        val pinSurvives = step(ModeLifecycleState(), ModeLifecycleEvent.Foregrounded, manualModeId = "plain")
        assertEquals("plain", pinSurvives.active.mode?.id)
        val scheduleSurvives = step(ModeLifecycleState(), ModeLifecycleEvent.Foregrounded, minute = 10 * 60)
        assertEquals("work", scheduleSurvives.active.mode?.id)
        assertEquals(ModeActivation.Schedule, scheduleSurvives.active.activation)
    }

    @Test
    fun `boundary ends nfc activation and reschedules`() {
        var state = foregrounded()
        state = step(state, ModeLifecycleEvent.TagDiscovered("tag-evening", atMs = 10_000)).state
        state = step(state, ModeLifecycleEvent.Backgrounded).state

        val boundary = step(state, ModeLifecycleEvent.BoundaryFired, minute = 17 * 60)
        assertNull(boundary.active.mode)
        assertNull(boundary.state.nfcActiveModeId)
        assertTrue(boundary.rescheduleAlarm)

        val back = step(boundary.state, ModeLifecycleEvent.Foregrounded, minute = 17 * 60)
        assertNull(back.active.mode)
    }

    @Test
    fun `deleting or unbinding the nfc mode clears its activation`() {
        var state = foregrounded()
        state = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000)).state
        val deleted = step(
            state,
            ModeLifecycleEvent.ModesOrPinChanged,
            modeList = listOf(evening, plain),
        )
        assertNull(deleted.state.nfcActiveModeId)
        assertNull(deleted.active.mode)

        val unbound = step(
            state,
            ModeLifecycleEvent.ModesOrPinChanged,
            modeList = listOf(work.copy(nfcTagId = null), evening, plain),
        )
        assertNull(unbound.state.nfcActiveModeId)
        assertNull(unbound.active.mode)
    }

    @Test
    fun `clock change re-derives from the clock and ends nfc activation`() {
        var state = foregrounded()
        state = step(state, ModeLifecycleEvent.TagDiscovered("tag-evening", atMs = 10_000)).state
        val jumped = step(state, ModeLifecycleEvent.ClockChanged, minute = 10 * 60)
        assertEquals("work", jumped.active.mode?.id)
        assertEquals(ModeActivation.Schedule, jumped.active.activation)
        assertNull(jumped.state.nfcActiveModeId)
        assertTrue(jumped.rescheduleAlarm)
    }

    @Test
    fun `a tag on the scheduled mode changes only the activation`() {
        val scheduled = step(ModeLifecycleState(), ModeLifecycleEvent.Foregrounded, minute = 10 * 60)
        assertEquals("work", scheduled.active.mode?.id)
        val tap = step(
            scheduled.state,
            ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000),
            minute = 10 * 60,
        )
        assertEquals("work", tap.active.mode?.id)
        assertEquals(ModeActivation.Nfc, tap.active.activation)

        val second = step(
            tap.state,
            ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 20_000),
            minute = 10 * 60,
        )
        assertEquals("work", second.active.mode?.id)
        assertEquals(ModeActivation.Schedule, second.active.activation)
    }

    @Test
    fun `state toString never contains the tag id`() {
        val state = step(foregrounded(), ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000)).state
        assertFalse(state.toString().contains("tag-work"))
    }

    @Test
    fun `do not disturb turns its mode on and off and takes over from a tag`() {
        val quiet = LauncherMode(id = "quiet", name = "Quiet", followsDoNotDisturb = true)
        val all = modes + quiet
        val tapped = step(foregrounded(), ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000), modeList = all)
        assertEquals("work", tapped.active.mode?.id)

        val on = step(tapped.state, ModeLifecycleEvent.DoNotDisturbChanged(on = true), modeList = all)
        assertEquals("quiet", on.active.mode?.id)
        assertEquals(ModeActivation.DoNotDisturb, on.active.activation)
        assertNull(on.state.nfcActiveModeId)

        val off = step(on.state, ModeLifecycleEvent.DoNotDisturbChanged(on = false), modeList = all)
        assertNull(off.active.mode)
    }

    @Test
    fun `do not disturb that was on before the start turns its mode on`() {
        val quiet = LauncherMode(id = "quiet", name = "Quiet", followsDoNotDisturb = true)
        val first = step(
            ModeLifecycleState(),
            ModeLifecycleEvent.DoNotDisturbChanged(on = true),
            modeList = listOf(quiet),
        )
        assertEquals("quiet", first.active.mode?.id)
    }

    @Test
    fun `choosing automatic ends the tag mode and the schedule takes over`() {
        val tapped = step(foregrounded(), ModeLifecycleEvent.TagDiscovered("tag-evening", atMs = 10_000))
        assertEquals("evening", tapped.active.mode?.id)

        val ended = step(tapped.state, ModeLifecycleEvent.TagModeEnded, minute = 10 * 60)
        assertNull(ended.state.nfcActiveModeId)
        assertEquals("work", ended.active.mode?.id)
        assertEquals(ModeActivation.Schedule, ended.active.activation)
    }
}
