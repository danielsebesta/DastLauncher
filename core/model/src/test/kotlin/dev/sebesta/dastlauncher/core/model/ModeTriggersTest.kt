package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModeTriggersTest {
    private val work = LauncherMode(
        id = "work",
        name = "Work",
        favourites = listOf(entry("com.example.mail")),
        hidden = listOf(entry("com.example.game")),
        schedule = ModeSchedule(days = setOf(1, 2, 3, 4, 5), startMinute = 9 * 60, endMinute = 17 * 60),
        nfcTagId = "tag-work",
    )
    private val night = LauncherMode(
        id = "night",
        name = "Night",
        schedule = ModeSchedule(days = setOf(5), startMinute = 22 * 60, endMinute = 7 * 60),
    )

    private fun entry(pkg: String, kind: ProfileKind = ProfileKind.Personal) =
        ModeEntry(pkg, "$pkg.Main", kind)

    @Test
    fun `bound tag activates, second tap returns to automatic`() {
        assertEquals(
            NfcTapResult.Activate("work"),
            ModeTriggers.onNfcTap(listOf(work), manualModeId = null, nfcActiveModeId = null, tappedTagId = "tag-work"),
        )
        assertEquals(
            NfcTapResult.ReturnToAutomatic,
            ModeTriggers.onNfcTap(
                listOf(work),
                manualModeId = null,
                nfcActiveModeId = "work",
                tappedTagId = "tag-work",
            ),
        )
    }

    @Test
    fun `manual pin beats nfc and unknown tag stores nothing`() {
        assertEquals(
            NfcTapResult.KeptManualPin("night"),
            ModeTriggers.onNfcTap(listOf(work, night), "night", null, "tag-work"),
        )
        assertEquals(
            NfcTapResult.UnknownTag,
            ModeTriggers.onNfcTap(listOf(work), null, null, "tag-other"),
        )
        // A dangling pin naming no mode does not block NFC.
        assertEquals(
            NfcTapResult.Activate("work"),
            ModeTriggers.onNfcTap(listOf(work), "deleted", null, "tag-work"),
        )
    }

    @Test
    fun `next boundary is the following edge, overnight and week wrap included`() {
        // Monday 08:00 -> work starts 09:00.
        assertEquals(60, ModeTriggers.minutesUntilNextBoundary(listOf(work), day = 1, minute = 8 * 60))
        // Monday 09:00 exactly: just evaluated, next edge is 17:00.
        assertEquals(8 * 60, ModeTriggers.minutesUntilNextBoundary(listOf(work), day = 1, minute = 9 * 60))
        // Friday 23:00, night window ends Saturday 07:00.
        assertEquals(8 * 60, ModeTriggers.minutesUntilNextBoundary(listOf(night), day = 5, minute = 23 * 60))
        // Sunday noon -> Monday 09:00.
        assertEquals(21 * 60, ModeTriggers.minutesUntilNextBoundary(listOf(work), day = 7, minute = 12 * 60))
        assertNull(ModeTriggers.minutesUntilNextBoundary(listOf(work.copy(schedule = null)), 1, 0))
        assertNull(ModeTriggers.minutesUntilNextBoundary(listOf(work), day = 0, minute = 0))
    }

    @Test
    fun `overlay is lossless and never surfaces a private entry`() {
        val mine = listOf(entry("com.example.mine"))
        assertEquals(mine, overlayFavourites(mine, null))
        val poisoned = work.copy(
            favourites = listOf(entry("com.example.secret", ProfileKind.Private), entry("com.example.mail")),
            hidden = listOf(entry("com.example.secret", ProfileKind.Private)),
        )
        assertEquals(listOf(entry("com.example.mail")), overlayFavourites(mine, poisoned))
        assertTrue(overlayHiddenExtra(emptyList(), poisoned).isEmpty())
        // Additive hidden: already user-hidden entries are not repeated, nothing is unhidden.
        assertTrue(overlayHiddenExtra(listOf(entry("com.example.game")), work).isEmpty())
        assertEquals(listOf(entry("com.example.game")), overlayHiddenExtra(emptyList(), work))
    }

    @Test
    fun `editor rules follow the model caps and delete policy`() {
        assertTrue(ModeEditorRules.canAddMode(LauncherMode.MAX_MODES - 1))
        assertFalse(ModeEditorRules.canAddMode(LauncherMode.MAX_MODES))
        assertFalse(ModeEditorRules.isSaveableName("  "))
        assertTrue(ModeEditorRules.isSaveableName(" Work "))
        assertFalse(ModeEditorRules.isSaveableName("x".repeat(LauncherMode.MAX_NAME_LENGTH + 1)))
        assertFalse(ModeEditorRules.deleteNeedsConfirmation(work.copy(schedule = null, nfcTagId = null), "night"))
        assertTrue(ModeEditorRules.deleteNeedsConfirmation(work, "night"))
        assertTrue(ModeEditorRules.deleteNeedsConfirmation(work.copy(schedule = null, nfcTagId = null), "work"))
        assertNull(ModeEditorRules.overrideAfterDelete("work", "work"))
        assertEquals("night", ModeEditorRules.overrideAfterDelete("night", "work"))
    }

    @Test
    fun `summary tokens classify days and overnight honestly`() {
        val active = ActiveMode(work, ModeActivation.Schedule)
        val tokens = work.summaryTokens(active)
        assertEquals(ScheduleDaysKind.Weekdays, tokens.daysKind)
        assertFalse(tokens.overnight)
        assertTrue(tokens.hasNfcTag)
        assertTrue(tokens.isActive)
        assertEquals(ModeActivation.Schedule, tokens.activation)
        val nightTokens = night.summaryTokens(active)
        assertEquals(ScheduleDaysKind.Custom, nightTokens.daysKind)
        assertEquals(listOf(5), nightTokens.customDays)
        assertTrue(nightTokens.overnight)
        assertFalse(nightTokens.isActive)
    }
}
