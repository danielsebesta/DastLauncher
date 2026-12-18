package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Launch routing, launch marks, the system-read guard and the private-space defaults. */
class LauncherAndMarksTest {
    private class FakeStarter : ActivityStarter {
        val calls = mutableListOf<String>()
        var result = true

        override fun startMainActivity(id: AppEntryId, sourceBounds: SourceBounds?): Boolean {
            calls += "main:${id.packageName}:${id.profileSerial}"
            return result
        }

        override fun startAppDetails(id: AppEntryId, sourceBounds: SourceBounds?): Boolean {
            calls += "details:${id.packageName}:${id.profileSerial}"
            return result
        }

        override fun startUninstall(id: AppEntryId): Boolean {
            calls += "uninstall:${id.packageName}:${id.profileSerial}"
            return result
        }
    }

    private fun opener(open: () -> Boolean) = object : LauncherSettingsOpener {
        override fun open(): Boolean = open()
    }

    @Test
    fun `launching another app starts it in its own profile`() {
        val starter = FakeStarter()
        var settingsOpened = false
        val launcher = DefaultAppLauncher(
            starter,
            opener {
                settingsOpened = true
                true
            },
            "example.launcher",
        )
        val id = AppEntryId("example.alpha", "example.Main", 10)

        assertTrue(launcher.launch(id))
        assertEquals(listOf("main:example.alpha:10"), starter.calls)
        assertFalse(settingsOpened)
    }

    @Test
    fun `launching the launcher itself opens settings and never starts home`() {
        val starter = FakeStarter()
        val launcher = DefaultAppLauncher(starter, opener { true }, "example.launcher")

        assertTrue(launcher.launch(AppEntryId("example.launcher", "example.Home", 0)))
        assertEquals(emptyList<String>(), starter.calls)
        // A settings opener that refuses reports the launch as failed.
        val refusing = DefaultAppLauncher(starter, opener { false }, "example.launcher")
        assertFalse(refusing.launch(AppEntryId("example.launcher", "example.Home", 0)))
    }

    @Test
    fun `app info and uninstall go to the starter even for the launcher itself`() {
        val starter = FakeStarter()
        val launcher = DefaultAppLauncher(starter, opener { true }, "example.launcher")
        val own = AppEntryId("example.launcher", "example.Home", 0)

        assertTrue(launcher.openAppInfo(own))
        assertTrue(launcher.uninstall(own))
        assertEquals(listOf("details:example.launcher:0", "uninstall:example.launcher:0"), starter.calls)
        starter.result = false
        assertFalse(launcher.launch(AppEntryId("example.alpha", "example.Main", 0)))
    }

    @Test
    fun `launch marks start at the process start and record per entry`() {
        val store = InMemoryLaunchMarkStore(WallClock { 1234L })
        val id = AppEntryId("example.alpha", "example.Main", 0)
        val other = AppEntryId("example.alpha", "example.Main", 10)

        assertEquals(1234L, store.marks.value.firstRunAt)
        assertEquals(emptyMap<AppEntryId, Long>(), store.marks.value.launchedInstallTimes)
        store.recordLaunch(id, firstInstallTime = 2000)
        store.recordLaunch(other, firstInstallTime = 3000)
        store.recordLaunch(id, firstInstallTime = 4000)
        assertEquals(mapOf(id to 4000L, other to 3000L), store.marks.value.launchedInstallTimes)
        assertEquals(1234L, store.marks.value.firstRunAt)
    }

    @Test
    fun `attempt returns the value and turns a system failure into null`() {
        assertEquals(42, attempt { 42 })
        assertNull(attempt { throw SecurityException("gone") })
        assertNull(attempt { throw IllegalStateException("gone") })
    }

    @Test
    fun `attempt never swallows cancellation`() {
        try {
            attempt { throw CancellationException("cancelled") }
            fail("cancellation must pass through")
        } catch (expected: CancellationException) {
            assertEquals("cancelled", expected.message)
        }
    }

    @Test
    fun `the private space defaults offer and do nothing`() = runTest {
        assertFalse(PrivateSpaceActions.None.offersSettings)
        assertFalse(DefaultPrivateSpaceHidePreference().hideWhenLocked.first())
    }

    @Test
    fun `redacted values never print a private name`() {
        val shortcut = AppShortcut(
            id = "secret-id",
            shortLabel = "Secret label",
            longLabel = "Secret long label",
            rank = 0,
            isManifest = true,
            isEnabled = true,
        )
        assertEquals("AppShortcut(count=1)", shortcut.toString())

        val change = PackageChange(profileSerial = 20, packageName = "example.secret")
        assertEquals("PackageChange(profileSerial=20)", change.toString())

        val activity = PlatformActivity(
            packageName = "example.secret",
            activityName = "example.SecretMain",
            label = "Secret label",
            firstInstallTime = 1,
        )
        assertFalse(activity.toString().contains("secret", ignoreCase = true))
        assertFalse(activity.toString().contains("Secret label"))
    }
}
