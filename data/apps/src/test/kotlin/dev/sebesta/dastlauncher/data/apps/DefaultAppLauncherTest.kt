package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultAppLauncherTest {
    private val starter = FakeActivityStarter()
    private val launcher = DefaultAppLauncher(starter)
    private val personalMail = AppEntryId("org.mail", "org.mail.Main", profileSerial = 0)
    private val workMail = AppEntryId("org.mail", "org.mail.Main", profileSerial = 10)

    @Test
    fun `a launch starts the entry's own activity in the entry's own profile`() {
        assertTrue(launcher.launch(workMail))

        assertEquals(
            listOf(FakeActivityStarter.Start(FakeActivityStarter.Start.Kind.MainActivity, workMail, null)),
            starter.starts,
        )
    }

    @Test
    fun `the same app in two profiles is two launches`() {
        launcher.launch(personalMail)
        launcher.launch(workMail)

        assertEquals(listOf(personalMail, workMail), starter.starts.map { it.id })
    }

    @Test
    fun `the source bounds reach the system`() {
        val bounds = SourceBounds(1, 2, 3, 4)

        launcher.launch(personalMail, bounds)

        assertEquals(bounds, starter.starts.single().sourceBounds)
    }

    @Test
    fun `an app the system can no longer start reports failure`() {
        starter.goneApps = setOf("org.mail")

        assertFalse(launcher.launch(personalMail))
    }

    @Test
    fun `a profile that is gone reports failure`() {
        starter.goneProfiles = setOf(10L)

        assertFalse(launcher.launch(workMail))
        assertTrue(launcher.launch(personalMail))
    }

    @Test
    fun `app info opens the app details and not the app`() {
        assertTrue(launcher.openAppInfo(workMail, SourceBounds(5, 6, 7, 8)))

        assertEquals(
            listOf(
                FakeActivityStarter.Start(
                    FakeActivityStarter.Start.Kind.AppDetails,
                    workMail,
                    SourceBounds(5, 6, 7, 8),
                ),
            ),
            starter.starts,
        )
    }
}
