package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.model.RailSize
import org.junit.Assert.assertEquals
import org.junit.Test

class RailSizeBackupMappingTest {
    @Test
    fun everySizeSurvivesABackup() {
        RailSize.entries.forEach { size ->
            assertEquals(size, RailSizeBackupMapping.fromWire(RailSizeBackupMapping.toWire(size)))
        }
    }

    @Test
    fun anOlderBackupKeepsTheDefault() {
        assertEquals(RailSize.Default, RailSizeBackupMapping.fromWire(null))
        assertEquals(RailSize.Default, RailSizeBackupMapping.fromWire("huge"))
    }
}
