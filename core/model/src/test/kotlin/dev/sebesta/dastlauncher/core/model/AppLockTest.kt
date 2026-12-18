package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockTest {
    private fun entry(pkg: String, kind: ProfileKind = ProfileKind.Personal) =
        ModeEntry(pkg, "$pkg.Main", kind)

    private val bank = entry("com.bank")
    private val secret = entry("com.secret")
    private val policy = AppLockPolicy(
        locked = setOf(bank),
        quickHidden = setOf(secret),
        graceSeconds = 60,
    )

    @Test
    fun `unlocked apps launch, locked apps ask`() {
        val session = AppLockSession(policy)
        assertEquals(LaunchGate.Allow, session.gateFor(entry("com.other"), monotonicSeconds = 0))
        assertEquals(LaunchGate.RequireBiometric, session.gateFor(bank, monotonicSeconds = 0))
    }

    @Test
    fun `grace window allows then expires`() {
        val session = AppLockSession(policy)
        session.recordUnlock(bank, monotonicSeconds = 100)
        assertEquals(LaunchGate.Allow, session.gateFor(bank, monotonicSeconds = 160))
        assertEquals(LaunchGate.RequireBiometric, session.gateFor(bank, monotonicSeconds = 161))
        // A clock reading before the unlock never counts as inside grace.
        assertEquals(LaunchGate.RequireBiometric, session.gateFor(bank, monotonicSeconds = 50))
    }

    @Test
    fun `screen off relocks when policy says so`() {
        val session = AppLockSession(policy)
        session.recordUnlock(bank, monotonicSeconds = 100)
        session.onScreenOff()
        assertEquals(LaunchGate.RequireBiometric, session.gateFor(bank, monotonicSeconds = 110))

        val relaxed = AppLockSession(policy.copy(relockOnScreenOff = false))
        relaxed.recordUnlock(bank, monotonicSeconds = 100)
        relaxed.onScreenOff()
        assertEquals(LaunchGate.Allow, relaxed.gateFor(bank, monotonicSeconds = 110))
    }

    @Test
    fun `quick hide hides only while active and wins over lock`() {
        val both = AppLockPolicy(locked = setOf(secret), quickHidden = setOf(secret))
        val session = AppLockSession(both)
        assertEquals(LaunchGate.RequireBiometric, session.gateFor(secret, monotonicSeconds = 0))
        session.setQuickHideActive(true)
        assertTrue(session.isQuickHideActive())
        assertEquals(LaunchGate.Hidden, session.gateFor(secret, monotonicSeconds = 0))
        session.setQuickHideActive(false)
        assertEquals(LaunchGate.RequireBiometric, session.gateFor(secret, monotonicSeconds = 0))
    }

    @Test
    fun `private entries are never stored and backup excludes sensitive by default`() {
        val dirty = AppLockPolicy(
            locked = setOf(bank, entry("com.private", ProfileKind.Private)),
            quickHidden = setOf(entry("com.private", ProfileKind.Private)),
        )
        assertEquals(setOf(bank), dirty.sanitised().locked)
        assertTrue(dirty.sanitised().quickHidden.isEmpty())
        assertTrue(dirty.backupEligible(includeSensitive = false).locked.isEmpty())
        assertEquals(setOf(bank), dirty.backupEligible(includeSensitive = true).locked)
        assertFalse(dirty.toString().contains("com.bank"))
    }
}
