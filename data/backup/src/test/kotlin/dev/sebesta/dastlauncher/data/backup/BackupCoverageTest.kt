package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.SettingCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BackupCoverageTest {
    private val found: Set<String> by lazy { StoredNameScanner.scan(repositoryRoot()) }

    @Test
    fun everyStoredValueHasABackupDecision() {
        assertEquals(emptyList<String>(), (found - BackupDecisions.all.keys).sorted())
    }

    @Test
    fun everyDecisionStillNamesSomethingStored() {
        assertEquals(emptyList<String>(), (BackupDecisions.all.keys - found).sorted())
    }

    @Test
    fun everyBackedUpSettingIsInTheCatalog() {
        val wireKeys = BackupDecisions.all.values.filter { it.startsWith(SETTING) }.map { it.removePrefix(SETTING) }
        val missing = wireKeys.filter { SettingCatalog.definition(it) == null }

        assertTrue("wire keys without a catalog entry: $missing", missing.isEmpty())
    }

    @Test
    fun theScanSeesEveryKindOfStoredName() {
        val kinds = found.map { it.substringBefore(':') }.toSet()

        assertEquals(setOf("key", "dynamic", "column", "store"), kinds)
    }

    private fun repositoryRoot(): File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    private companion object {
        const val SETTING = "setting "
    }
}
