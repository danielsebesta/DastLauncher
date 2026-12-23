package dev.sebesta.dastlauncher.feature.settings

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class IconPackPickerGoldenPresenceTest {
    @Test
    fun iconsLightGoldenIsPresentAndNonBlank() {
        val golden = File("src/test/screenshots/Icons_Light.png")
        assertTrue("Missing $golden", golden.isFile)
        assertTrue("Blank golden $golden (${golden.length()} bytes)", golden.length() > 1_000L)
    }
}
