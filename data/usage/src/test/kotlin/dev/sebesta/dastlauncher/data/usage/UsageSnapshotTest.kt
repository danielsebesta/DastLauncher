package dev.sebesta.dastlauncher.data.usage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsageSnapshotTest {
    private val app = UsageKey(UsageKind.App, "com.example.app")
    private val snapshot = UsageSnapshot(
        mapOf(
            app to UsageRecord(score = 7.0, lastUsedMillis = 1_234L),
            UsageKey(UsageKind.App, "com.example.rare") to UsageRecord(score = 0.5, lastUsedMillis = 5L),
        ),
    )

    @Test
    fun `a recorded score maps to its level`() {
        assertEquals(3, snapshot.level(app))
        assertEquals(7.0, snapshot.score(app), 0.0)
    }

    @Test
    fun `an unrecorded key has no score, level or last use`() {
        val missing = UsageKey(UsageKind.App, "com.example.missing")
        assertEquals(0, snapshot.level(missing))
        assertEquals(0.0, snapshot.score(missing), 0.0)
        assertNull(snapshot.lastUsedMillis(missing))
    }

    @Test
    fun `last used is the recorded moment`() {
        assertEquals(1_234L, snapshot.lastUsedMillis(app))
    }

    @Test
    fun `kind profile and id all distinguish keys`() {
        assertEquals(0, snapshot.level(UsageKey(UsageKind.Shortcut, "com.example.app")))
        assertEquals(0, snapshot.level(UsageKey(UsageKind.App, "com.example.app", ProfileKind.Work)))
        assertEquals(0, snapshot.level(UsageKey(UsageKind.App, "com.example.other")))
    }

    @Test
    fun `the empty snapshot records nothing`() {
        assertEquals(0, UsageSnapshot.Empty.level(app))
        assertNull(UsageSnapshot.Empty.lastUsedMillis(app))
    }

    @Test
    fun `a key defaults to the personal profile`() {
        assertEquals(ProfileKind.Personal, UsageKey(UsageKind.Setting, "theme").profile)
    }
}
