package dev.sebesta.dastlauncher

import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.crash.CrashGuard
import dev.sebesta.dastlauncher.crash.CrashLoopTracker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

@RunWith(RobolectricTestRunner::class)
class LauncherRestartTest {
    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val crashFiles = File(application.noBackupFilesDir, CrashLoopTracker.DIRECTORY_NAME)

    @Test
    fun homeStartsInAClearedTaskBeforeTheProcessEnds() {
        var startedBeforeTheEnd: Intent? = null

        LauncherRestart(application) { startedBeforeTheEnd = shadowOf(application).nextStartedActivity }.restart()

        val started = checkNotNull(startedBeforeTheEnd)
        assertEquals(HomeActivity::class.java.name, started.component?.className)
        val wanted = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        assertEquals(wanted, started.flags and wanted)
        assertNull(shadowOf(application).nextStartedActivity)
    }

    @Test
    fun aRestartLeavesTheDataAloneAndIsNotACrash() {
        val kept = File(application.filesDir, "kept.txt").apply { writeText("kept") }

        repeat(CrashLoopTracker.TRIGGER_COUNT) { LauncherRestart(application) {}.restart() }

        assertEquals("kept", kept.readText())
        assertTrue(crashFiles.listFiles().orEmpty().isEmpty())
        assertEquals("", CrashGuard.tracker(application).readReport())
        assertFalse(CrashGuard.tracker(application).recordCrash(nowMillis = 1L, report = "first"))
    }
}
