package dev.sebesta.dastlauncher.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsDefaultsTest {
    @Test
    fun `only discarded transferred data reports itself as found`() {
        assertFalse(InstallState.FreshInstall.transferredDataFound)
        assertFalse(InstallState.Unchanged.transferredDataFound)
        assertTrue(InstallState.TransferredDataDiscarded.transferredDataFound)
        assertFalse(InstallState.SettingsCopyRestored.transferredDataFound)
        assertEquals(4, InstallState.entries.size)
    }
}
