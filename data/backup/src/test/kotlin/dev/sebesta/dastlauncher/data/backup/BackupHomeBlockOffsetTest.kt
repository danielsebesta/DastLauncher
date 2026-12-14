package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.resolved
import org.junit.Assert.assertEquals
import org.junit.Test

/** The "Move clock & favourites" offset: absent in older files, so it must resolve to the default. */
class BackupHomeBlockOffsetTest {
    @Test
    fun aMissingOffsetResolvesToTheDefault() {
        val settings = BackupSettings().resolved()

        assertEquals(0, settings.numbers.getValue(SettingKey.HOME_BLOCK_OFFSET_DP))
    }

    @Test
    fun anOffsetOutsideTheRangeResolvesToTheDefault() {
        listOf(-33, 601).forEach { offset ->
            val settings = BackupSettings(numbers = mapOf(SettingKey.HOME_BLOCK_OFFSET_DP to offset)).resolved()

            assertEquals(0, settings.numbers.getValue(SettingKey.HOME_BLOCK_OFFSET_DP))
        }
    }

    @Test
    fun anOffsetInsideTheRangeIsKept() {
        listOf(-32, 96, 600).forEach { offset ->
            val settings = BackupSettings(numbers = mapOf(SettingKey.HOME_BLOCK_OFFSET_DP to offset)).resolved()

            assertEquals(offset, settings.numbers.getValue(SettingKey.HOME_BLOCK_OFFSET_DP))
        }
    }
}
