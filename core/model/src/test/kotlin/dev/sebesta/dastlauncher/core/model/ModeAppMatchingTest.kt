package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModeAppMatchingTest {
    private fun app(
        label: String,
        profile: ProfileKind = ProfileKind.Personal,
        hidden: HiddenLevel = HiddenLevel.Shown,
    ) = AppEntry(
        id = AppEntryId("com.example.${label.lowercase()}", "Main", if (profile == ProfileKind.Personal) 0 else 10),
        label = label,
        profileKind = profile,
        section = label.take(1),
        hiddenLevel = hidden,
    )

    private fun entry(label: String, profile: ProfileKind = ProfileKind.Personal) =
        ModeEntry("com.example.${label.lowercase()}", "Main", profile)

    private fun mode(hidden: List<ModeEntry>) = LauncherMode(id = "work", name = "Work", hidden = hidden)

    @Test
    fun `no mode hides nothing extra`() {
        val apps = listOf(app("Game"), app("Mail", hidden = HiddenLevel.Never))
        assertTrue(modeHiddenExtra(apps, null).isEmpty())
        assertFalse(apps[0].isModeHidden(emptyList()))
    }

    @Test
    fun `mode hidden is additive and never unhides a user hidden app`() {
        val game = app("Game")
        val mail = app("Mail", hidden = HiddenLevel.SearchOnly)
        val gone = app("Gone", hidden = HiddenLevel.Never)
        val extra = modeHiddenExtra(
            listOf(game, mail, gone),
            mode(listOf(entry("Game"), entry("Mail"), entry("Gone"))),
        )
        // Mail is search-only: still in search, so the mode hiding it is
        // extra. Gone is already never, so it is not extra and stays hidden
        // by the user's own level, mode or no mode.
        assertEquals(listOf(entry("Game"), entry("Mail")), extra)
        assertTrue(game.isModeHidden(extra))
        assertTrue(mail.isModeHidden(extra))
        assertFalse(gone.isModeHidden(extra))
    }

    @Test
    fun `a mode naming nothing extra leaves every app alone`() {
        val apps = listOf(app("Game"), app("Mail"))
        val extra = modeHiddenExtra(apps, mode(listOf(entry("Absent"))))
        assertEquals(listOf(entry("Absent")), extra)
        assertTrue(apps.none { it.isModeHidden(extra) })
    }

    @Test
    fun `work entry matches work and clone but not personal`() {
        val extra = listOf(entry("Mail", ProfileKind.Work))
        assertTrue(app("Mail", ProfileKind.Work).isModeHidden(extra))
        assertTrue(app("Mail", ProfileKind.Clone).isModeHidden(extra))
        assertFalse(app("Mail", ProfileKind.Personal).isModeHidden(extra))
    }

    @Test
    fun `personal entry matches only personal`() {
        val extra = listOf(entry("Mail", ProfileKind.Personal))
        assertTrue(app("Mail", ProfileKind.Personal).isModeHidden(extra))
        assertFalse(app("Mail", ProfileKind.Work).isModeHidden(extra))
        assertFalse(app("Mail", ProfileKind.Clone).isModeHidden(extra))
    }

    @Test
    fun `a renamed activity is not matched, exactly as on home`() {
        val renamed = app("Game").copy(id = AppEntryId("com.example.game", "NewMain", 0))
        assertFalse(renamed.isModeHidden(listOf(entry("Game"))))
    }

    @Test
    fun `private space is never named or matched, even by a poisoned mode`() {
        val secret = app("Vault", ProfileKind.Private)
        assertNull(secret.toModeEntryOrNull())
        val poisoned = mode(listOf(entry("Vault", ProfileKind.Private), entry("Vault", ProfileKind.Personal)))
        val extra = modeHiddenExtra(listOf(app("Maps"), secret), poisoned)
        // The private mode entry is dropped by sanitised(); the personal one
        // names a personal app that does not exist here, never the private one.
        assertEquals(listOf(entry("Vault", ProfileKind.Personal)), extra)
        assertFalse(secret.isModeHidden(extra))
        assertFalse(secret.matchesModeEntry(entry("Vault", ProfileKind.Private)))
    }

    @Test
    fun `clone reads back as work in a mode entry`() {
        assertEquals(
            entry("Mail", ProfileKind.Work),
            app("Mail", ProfileKind.Clone).toModeEntryOrNull(),
        )
    }
}
