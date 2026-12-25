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
        wallpaperRef = "content://wallpaper/work",
    )
    private val evening = LauncherMode(
        id = "evening",
        name = "Evening",
        nfcTagId = "tag-evening",
        wallpaperRef = "content://wallpaper/evening",
    )
    private val plain = LauncherMode(id = "plain", name = "Plain")
    private val modes = listOf(work, evening, plain)

    private fun step(
        state: ModeLifecycleState,
        event: ModeLifecycleEvent,
        manualModeId: String? = null,
        day: Int = 1,
        minute: Int = 8 * 60,
        modeList: List<LauncherMode> = modes,
    ): ModeLifecycleTransition = ModeLifecycle.transition(state, event, modeList, manualModeId, day, minute)

    private fun foregrounded(manualModeId: String? = null, minute: Int = 8 * 60): ModeLifecycleState =
        step(ModeLifecycleState(), ModeLifecycleEvent.Foregrounded, manualModeId, minute = minute).state

    @Test
    fun `reader runs only in the foreground and a background tag is ignored`() {
        val started = step(ModeLifecycleState(), ModeLifecycleEvent.Foregrounded)
        assertTrue(ModeLifecycleEffect.StartReader in started.effects)
        assertTrue(ModeLifecycleEffect.RescheduleBoundaryAlarm in started.effects)
        assertFalse(started.effects.any { it is ModeLifecycleEffect.Announce })
        assertFalse(started.effects.any { it is ModeLifecycleEffect.CommitUndo })

        val stopped = step(started.state, ModeLifecycleEvent.Backgrounded)
        assertEquals(listOf(ModeLifecycleEffect.StopReader), stopped.effects)

        val ignored = step(
            stopped.state,
            ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000),
        )
        assertTrue(ignored.effects.isEmpty())
        assertNull(ignored.state.nfcActiveModeId)
        assertNull(ignored.active.mode)
    }

    @Test
    fun `held tag is not a second tap, deliberate second tap returns to automatic`() {
        var state = foregrounded()
        val tap = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000))
        assertEquals("work", tap.active.mode?.id)
        assertEquals(ModeActivation.Nfc, tap.active.activation)
        state = tap.state

        for (atMs in listOf(10_400L, 11_000L, 11_499L)) {
            val held = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs))
            assertTrue("held at $atMs", held.effects.isEmpty())
            assertEquals("work", held.active.mode?.id)
        }

        val second = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 11_500))
        assertNull(second.active.mode)
        assertNull(second.state.nfcActiveModeId)
        assertTrue(
            ModeLifecycleEffect.Announce(ModeAnnouncement.Automatic) in second.effects,
        )
        assertTrue(
            ModeLifecycleEffect.CommitUndo("work", null) in second.effects,
        )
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
    fun `unknown tag announces once and held repeats stay quiet`() {
        val state = foregrounded()
        val unknown = step(state, ModeLifecycleEvent.TagDiscovered("tag-other", atMs = 10_000))
        assertEquals(
            listOf(ModeLifecycleEffect.Announce(ModeAnnouncement.UnknownTag)),
            unknown.effects,
        )
        val held = step(unknown.state, ModeLifecycleEvent.TagDiscovered("tag-other", atMs = 10_800))
        assertTrue(held.effects.isEmpty())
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
        assertEquals(
            listOf(ModeLifecycleEffect.Announce(ModeAnnouncement.KeptManualPin("Plain"))),
            tap.effects,
        )
        assertEquals("plain", tap.active.mode?.id)

        val unpinned = step(tap.state, ModeLifecycleEvent.ModesOrPinChanged, manualModeId = null)
        assertNull(unpinned.active.mode)
        assertNull(unpinned.state.nfcActiveModeId)
    }

    @Test
    fun `process restart and reboot never resurrect an nfc pin`() {
        var state = foregrounded()
        state = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000)).state
        assertEquals("work", state.activeModeId)

        val restarted = step(
            ModeLifecycleState(),
            ModeLifecycleEvent.ProcessRestarted,
        )
        assertNull(restarted.state.nfcActiveModeId)
        assertNull(restarted.active.mode)
        val back = step(restarted.state, ModeLifecycleEvent.Foregrounded)
        assertNull(back.active.mode)
        assertFalse(back.effects.any { it is ModeLifecycleEffect.Announce })

        val pinSurvives = step(
            ModeLifecycleState(),
            ModeLifecycleEvent.ProcessRestarted,
            manualModeId = "plain",
        )
        assertEquals("plain", pinSurvives.active.mode?.id)
        val scheduleSurvives = step(
            ModeLifecycleState(),
            ModeLifecycleEvent.ProcessRestarted,
            minute = 10 * 60,
        )
        assertEquals("work", scheduleSurvives.active.mode?.id)
        assertEquals(ModeActivation.Schedule, scheduleSurvives.active.activation)
    }

    @Test
    fun `boundary ends nfc activation, reschedules and holds the announcement until return`() {
        var state = foregrounded()
        state = step(state, ModeLifecycleEvent.TagDiscovered("tag-evening", atMs = 10_000)).state
        state = step(state, ModeLifecycleEvent.Backgrounded).state

        val boundary = step(state, ModeLifecycleEvent.BoundaryFired, minute = 17 * 60)
        assertNull(boundary.active.mode)
        assertNull(boundary.state.nfcActiveModeId)
        assertTrue(ModeLifecycleEffect.RescheduleBoundaryAlarm in boundary.effects)
        assertFalse(boundary.effects.any { it is ModeLifecycleEffect.Announce })
        assertEquals(ModeAnnouncement.Automatic, boundary.state.pendingAnnouncement)

        val back = step(boundary.state, ModeLifecycleEvent.Foregrounded, minute = 17 * 60)
        assertTrue(ModeLifecycleEffect.StartReader in back.effects)
        assertTrue(
            ModeLifecycleEffect.Announce(ModeAnnouncement.Automatic) in back.effects,
        )
        assertNull(back.state.pendingAnnouncement)
    }

    @Test
    fun `wallpaper captures once, keeps the capture across modes and restores on exit`() {
        var state = foregrounded()
        val enter = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000))
        assertTrue(
            ModeLifecycleEffect.ApplyWallpaper("work", "content://wallpaper/work", captureFirst = true) in
                enter.effects,
        )
        state = step(
            enter.state,
            ModeLifecycleEvent.WallpaperApplied("work", captureHeld = true),
        ).state
        assertTrue(state.wallpaperCaptureHeld)

        val across = step(state, ModeLifecycleEvent.TagDiscovered("tag-evening", atMs = 20_000))
        assertTrue(
            ModeLifecycleEffect.ApplyWallpaper(
                "evening",
                "content://wallpaper/evening",
                captureFirst = false,
            ) in across.effects,
        )
        state = step(
            across.state,
            ModeLifecycleEvent.WallpaperApplied("evening", captureHeld = true),
        ).state

        val leave = step(state, ModeLifecycleEvent.TagDiscovered("tag-evening", atMs = 30_000))
        assertNull(leave.active.mode)
        assertTrue(ModeLifecycleEffect.RestoreWallpaper in leave.effects)
        assertNull(leave.state.appliedWallpaperModeId)
        assertFalse(leave.state.wallpaperCaptureHeld)
    }

    @Test
    fun `without a capture nothing is restored and a failed apply is retried later`() {
        var state = foregrounded()
        val enter = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000))
        state = step(
            enter.state,
            ModeLifecycleEvent.WallpaperApplied("work", captureHeld = false),
        ).state
        val leave = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 20_000))
        assertFalse(ModeLifecycleEffect.RestoreWallpaper in leave.effects)

        var retryState = foregrounded()
        val failedEnter = step(retryState, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000))
        retryState = step(
            failedEnter.state,
            ModeLifecycleEvent.WallpaperApplyFailed("work", captureHeld = true),
        ).state
        assertNull(retryState.appliedWallpaperModeId)
        val retry = step(retryState, ModeLifecycleEvent.ModesOrPinChanged)
        assertTrue(
            retry.effects.any {
                it is ModeLifecycleEffect.ApplyWallpaper && it.modeId == "work" && !it.captureFirst
            },
        )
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
        assertTrue(ModeLifecycleEffect.RescheduleBoundaryAlarm in jumped.effects)
    }

    @Test
    fun `same mode by schedule then nfc announces the reason without committing undo`() {
        val state = foregrounded(minute = 10 * 60)
        assertEquals("work", state.activeModeId)
        val tap = step(
            state,
            ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000),
            minute = 10 * 60,
        )
        assertEquals(ModeActivation.Nfc, tap.active.activation)
        assertTrue(
            ModeLifecycleEffect.Announce(ModeAnnouncement.ModeOn("Work", ModeActivation.Nfc)) in
                tap.effects,
        )
        assertFalse(tap.effects.any { it is ModeLifecycleEffect.CommitUndo })

        val second = step(
            tap.state,
            ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 20_000),
            minute = 10 * 60,
        )
        assertEquals("work", second.active.mode?.id)
        assertEquals(ModeActivation.Schedule, second.active.activation)
        assertTrue(
            ModeLifecycleEffect.Announce(ModeAnnouncement.ModeOn("Work", ModeActivation.Schedule)) in
                second.effects,
        )
    }

    @Test
    fun `state toString never contains the tag id`() {
        var state = foregrounded()
        state = step(state, ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000)).state
        assertFalse(state.toString().contains("tag-work"))
    }

    @Test
    fun `do not disturb turns its mode on and off and takes over from a tag`() {
        val quiet = LauncherMode(id = "quiet", name = "Quiet", followsDoNotDisturb = true)
        val all = modes + quiet
        val tapped = step(foregrounded(), ModeLifecycleEvent.TagDiscovered("tag-work", atMs = 10_000), modeList = all)
        assertEquals("work", tapped.active.mode?.id)

        val on = step(tapped.state, ModeLifecycleEvent.DoNotDisturbChanged(on = true), modeList = all)
        assertEquals(ModeActivation.DoNotDisturb, on.active.activation)
        assertNull(on.state.nfcActiveModeId)
        assertTrue(
            ModeLifecycleEffect.Announce(ModeAnnouncement.ModeOn("Quiet", ModeActivation.DoNotDisturb)) in on.effects,
        )

        val off = step(on.state, ModeLifecycleEvent.DoNotDisturbChanged(on = false), modeList = all)
        assertNull(off.active.mode)
        assertTrue(ModeLifecycleEffect.Announce(ModeAnnouncement.Automatic) in off.effects)
    }

    @Test
    fun `do not disturb that was on before the start is not announced and survives a restart`() {
        val quiet = LauncherMode(id = "quiet", name = "Quiet", followsDoNotDisturb = true)
        val first = step(
            ModeLifecycleState(),
            ModeLifecycleEvent.DoNotDisturbChanged(on = true),
            modeList = listOf(quiet),
        )
        assertEquals("quiet", first.active.mode?.id)
        assertFalse(first.effects.any { it is ModeLifecycleEffect.Announce })

        val restarted = step(first.state, ModeLifecycleEvent.ProcessRestarted, modeList = listOf(quiet))
        assertEquals("quiet", restarted.active.mode?.id)
    }
}
