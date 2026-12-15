package dev.sebesta.dastlauncher.data.apps

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * App index spec rules 56 and 65: nothing about Private Space is a preference key, a database, or a new
 * resettable store. The scan is the source of the modules that could grow one; a key that merely contains
 * the word would be a place a private name could be written.
 */
class PrivateSpaceStoreKeysTest {
    @Test
    fun `no store key names the private space and data apps adds no store`() {
        val apps = File("src/main")
        val home = File("../../feature/home/src/main")
        assertTrue(apps.isDirectory)
        assertTrue("feature/home sources were not found from data/apps", home.isDirectory)

        val sources = listOf(apps, home).flatMap { root ->
            root.walk().filter { it.isFile && it.extension == "kt" }.toList()
        }
        val keys = sources.flatMap { file -> KEY.findAll(file.readText()).map { it.groupValues[1] } }
        assertTrue(keys.none { it.contains("private", ignoreCase = true) })

        val appsText = apps.walk().filter { it.isFile && it.extension == "kt" }.joinToString("\n") { it.readText() }
        assertFalse(appsText.contains("ResettableStore"))
        assertFalse(appsText.contains("preferencesDataStore"))
        assertFalse(appsText.contains("SharedPreferences"))
        assertFalse(appsText.contains("@Entity"))
        assertFalse(appsText.contains("@Database"))
    }

    private companion object {
        val KEY = Regex("""(?:boolean|string|int|long|float|double|stringSet)PreferencesKey\(\s*"([^"]+)"""")
    }
}
