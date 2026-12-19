package dev.sebesta.dastlauncher.data.apps

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ManifestTest {
    private val manifest = File(
        "src/main/AndroidManifest.xml",
    ).readText().replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")

    @Test
    fun `apps are found with a launcher query instead of QUERY_ALL_PACKAGES`() {
        assertFalse(manifest.contains("QUERY_ALL_PACKAGES"))
        assertTrue(manifest.contains("<queries>"))
        assertTrue(manifest.contains("android.intent.category.LAUNCHER"))
    }

    @Test
    fun `the module needs no network`() {
        assertFalse(manifest.contains("android.permission.INTERNET"))
    }

    @Test
    fun `the private profile can be listed when DastLauncher is the home app`() {
        assertTrue(manifest.contains("android.permission.ACCESS_HIDDEN_PROFILES"))
    }
}
