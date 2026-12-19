package dev.sebesta.dastlauncher.feature.settings

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class IconPackPickerGoldenPresenceTest {
    @Test
    fun iconPacksLightGoldenIsPresentAndNonBlank() {
        val golden = File("src/test/screenshots/IconPacks_Light.png")
        assertTrue("Missing $golden", golden.isFile)
        assertTrue("Blank golden $golden (${golden.length()} bytes)", golden.length() > 1_000L)
    }
}
