package dev.sebesta.dastlauncher

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The home window must never keep the screen on, or the system screen saver can never start while charging
 * (home design brief: "Do Not Disturb, bedtime, battery saver, screen saver"). Guarded by scanning the app's
 * own sources, where the home window lives.
 */
class HomeWindowScreenSaverTest {
    @Test
    fun nothingInTheAppSetsKeepScreenOn() {
        val sources = File("src/main/kotlin").walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()
        assertTrue("No Kotlin source found to scan", sources.isNotEmpty())

        val forbidden = listOf("FLAG_KEEP_SCREEN_ON", "keepScreenOn")
        forbidden.forEach { token ->
            val offender = sources.firstOrNull { it.readText().contains(token) }
            assertFalse("$token must not appear in the app sources, found in ${offender?.name}", offender != null)
        }
    }
}
