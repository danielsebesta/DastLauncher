package dev.sebesta.dastlauncher.data.icons

import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IconPackManifestTest {
    @Test
    fun `queries include the fede icon pack signature in action and category form`() {
        val manifest = moduleManifest()
        assertTrue(manifest.contains("""android:name="com.fede.launcher.THEME_ICONPACK""""))
        assertTrue(manifest.contains("org.adw.launcher.THEMES"))
        assertTrue(manifest.contains("app.lawnchair.icons.THEMED_ICON"))
    }

    private fun moduleManifest(): String {
        val moduleDir = Paths.get("").toAbsolutePath().normalize()
        val source = moduleDir.resolve("src/main/AndroidManifest.xml")
        check(Files.isRegularFile(source)) { "manifest not found at $source" }
        return Files.readString(source)
    }
}
