package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSampleTest {
    @Test
    fun formatVersion1SampleImports() {
        val bytes = sampleBytes()
        val first = BackupCodec.parse(bytes)
        assertTrue(first is BackupReady)
        val ready = first as BackupReady
        val again = BackupCodec.parse(BackupCodec.serialise(ready.document).encodeToByteArray()) as BackupReady
        val summary = requirePlan(
            plan(
                document = ready.document,
                apps = installed(
                    ref("com.example.mail", ".Inbox"),
                    ref("com.example.notes"),
                    ref("com.example.music"),
                    ref("com.example.hidden"),
                    ref("com.example.weather", ".Forecast"),
                ),
                iconPacks = setOf("com.example.icons"),
                invalid = ready.invalidSections,
            ),
        )

        assertEquals(ready.document, again.document)
        assertEquals(BackupCodec.FORMAT_VERSION, ready.document.formatVersion)
        assertTrue(ready.invalidSections.isEmpty())
        assertTrue(summary.warnings.isEmpty())
        assertEquals(SettingKey.THEME_DARK, summary.applied.settings?.choices?.getValue(SettingKey.THEME))
        assertEquals(SettingKey.THUMB_LEFT, summary.applied.settings?.choices?.getValue(SettingKey.THUMB_SIDE))
        assertEquals(80, summary.applied.settings?.numbers?.getValue(SettingKey.HOME_BLOCK_OFFSET_DP))
        assertEquals(true, summary.applied.settings?.flags?.getValue(SettingKey.SHOW_ICONS))
        assertEquals("com.example.mail", summary.applied.favourites?.single()?.app?.packageName)
        assertEquals("Hudba", summary.applied.renames?.single()?.label)
        assertEquals("Everyday", summary.applied.folders?.single()?.name)
        assertEquals(HiddenLevel.NEVER, summary.applied.hiddenApps?.single()?.level)
        assertEquals("inbox", summary.applied.iconChoices?.single()?.iconName)
        assertEquals(96, summary.extras.widgets?.single()?.layout?.heightDp)
        assertEquals(WebSearchId.DUCKDUCKGO, summary.applied.webSearch?.defaultEngineId)
    }

    private fun sampleBytes(): ByteArray {
        val stream = checkNotNull(javaClass.classLoader.getResourceAsStream("dastlauncher-backup-v1.json"))
        return stream.use { it.readBytes() }
    }
}
