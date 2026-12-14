package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.standardWebSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupUnknownAppIconTest {
    @Test
    fun aFileWithoutTheChoiceReadsAsTheAppsOwnIcon() {
        val ready = parseText(MINIMAL_BACKUP) as BackupReady

        assertEquals(
            SettingKey.UNKNOWN_APP_ICON_OWN,
            ready.document.settings.choices.getValue(SettingKey.UNKNOWN_APP_ICON_FALLBACK),
        )
    }

    @Test
    fun everyKnownChoiceRoundTripsThroughExportAndParse() {
        listOf(
            SettingKey.UNKNOWN_APP_ICON_OWN,
            SettingKey.UNKNOWN_APP_ICON_MONOGRAM,
            SettingKey.UNKNOWN_APP_ICON_RING,
        ).forEach { choice ->
            val json = exportJson(BackupSettings(choices = mapOf(SettingKey.UNKNOWN_APP_ICON_FALLBACK to choice)))
            val parsed = BackupCodec.parse(json.encodeToByteArray()) as BackupReady

            assertTrue(json.contains(""""unknown_app_icon_fallback": "$choice""""))
            assertEquals(choice, parsed.document.settings.choices.getValue(SettingKey.UNKNOWN_APP_ICON_FALLBACK))
        }
    }

    @Test
    fun anUnrecognisedChoiceFromANewerVersionFallsBackToTheDefault() {
        val ready = parseText(
            """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12",""" +
                """"settings":{"unknown_app_icon_fallback":"sparkles"}}""",
        ) as BackupReady

        assertEquals(
            SettingKey.UNKNOWN_APP_ICON_OWN,
            ready.document.settings.choices.getValue(SettingKey.UNKNOWN_APP_ICON_FALLBACK),
        )
    }

    private fun exportJson(settings: BackupSettings): String {
        val document = BackupCodec.export(
            ExportRequest(
                appVersion = "1",
                writtenOn = LocalDate.of(YEAR, MONTH, DAY),
                includeUsageHistory = false,
                settings = settings,
                webSearch = standardWebSearch(),
                stored = StoredLauncherData(),
            ),
        )
        return BackupCodec.serialise(document)
    }

    private companion object {
        const val YEAR: Int = 2026
        const val MONTH: Int = 12
        const val DAY: Int = 12
    }
}
