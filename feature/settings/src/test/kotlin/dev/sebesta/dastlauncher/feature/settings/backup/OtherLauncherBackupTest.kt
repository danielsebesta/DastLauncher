package dev.sebesta.dastlauncher.feature.settings.backup

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OtherLauncherBackupTest {
    @Test
    fun anEncryptedFileIsKnownByItsHeader() {
        assertTrue(OtherLauncherBackup.isOne("nlb".encodeToByteArray() + ByteArray(32) { it.toByte() }))
    }

    @Test
    fun nothingElseIsTakenForOne() {
        listOf("", "nl", "nlb", "{\"format\":1}", "PK\u0003\u0004").forEach { content ->
            assertFalse(content, OtherLauncherBackup.isOne(content.encodeToByteArray()))
        }
    }
}
