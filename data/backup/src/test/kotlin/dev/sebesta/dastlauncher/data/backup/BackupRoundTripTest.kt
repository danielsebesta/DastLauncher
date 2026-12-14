package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BackupRoundTripTest {
    @Test
    fun serialiseAndParseRoundTrip() {
        val exported = BackupCodec.export(exportRequest(includeUsageHistory = true))
        val parsed = BackupCodec.parse(BackupCodec.serialise(exported).encodeToByteArray())

        assertTrue(parsed is BackupReady)
        val ready = parsed as BackupReady
        assertEquals(emptySet<BackupSection>(), ready.invalidSections)
        assertEquals(exported, ready.document)
        assertEquals(QUOTED_LABEL, ready.document.layout.renames.single().label)
        assertTrue(ready.document.webSearch.engines.any { it.id == "example" })
        assertFalse(ready.document.webSearch.engines.any { it.id == "bad" })
    }

    @Test
    fun theHomeBlockOffsetTravelsInTheFile() {
        val json = BackupCodec.serialise(BackupCodec.export(exportRequest(includeUsageHistory = false)))

        assertTrue(json.contains(""""home_block_offset_dp": 48"""))
    }

    @Test
    fun exportDropsPrivateSpaceNotificationWidgetIdAndProfileId() {
        val json = BackupCodec.serialise(BackupCodec.export(exportRequest(includeUsageHistory = false)))

        assertFalse(json.contains(PRIVATE_PACKAGE))
        assertFalse(json.contains(NOTIFICATION))
        assertFalse(json.contains(WIDGET_ID.toString()))
        assertFalse(json.contains(PROFILE_SERIAL.toString()))
        assertFalse(json.contains("appWidgetId"))
        assertFalse(json.contains("profileSerial"))
        assertFalse(json.contains("show_private_space"))
        assertFalse(json.contains(USAGE_HISTORY_FIELD))
        assertTrue(json.contains(""""profileKind": "work""""))
    }

    @Test
    fun usageHistoryIsWrittenOnlyWhenRequested() {
        val json = BackupCodec.serialise(BackupCodec.export(exportRequest(includeUsageHistory = true)))

        assertTrue(json.contains(USAGE_HISTORY_FIELD))
        assertTrue(json.contains("com.example.mail/.Inbox"))
        assertFalse(json.contains(PRIVATE_PACKAGE))
    }

    @Test
    fun suggestedFileNameUsesTheDate() {
        assertEquals("DastLauncher backup 2026-12-12", BackupCodec.suggestedFileName(LocalDate.of(YEAR, MONTH, DAY)))
    }

    @Test
    fun installOriginDependsOnlyOnTheMarkerAndStoredData() {
        assertEquals(InstallOrigin.FRESH, BackupCodec.installOrigin(markerPresent = false, storedDataPresent = false))
        assertEquals(InstallOrigin.LOCAL, BackupCodec.installOrigin(markerPresent = true, storedDataPresent = false))
        assertEquals(InstallOrigin.LOCAL, BackupCodec.installOrigin(markerPresent = true, storedDataPresent = true))
        val transferred = BackupCodec.installOrigin(markerPresent = false, storedDataPresent = true)
        assertEquals(InstallOrigin.TRANSFERRED, transferred)
        assertTrue(transferred.discardsStoredData)
        assertFalse(InstallOrigin.LOCAL.discardsStoredData)
    }
}

private fun exportRequest(includeUsageHistory: Boolean): ExportRequest = ExportRequest(
    appVersion = "1.0.0",
    writtenOn = LocalDate.of(YEAR, MONTH, DAY),
    includeUsageHistory = includeUsageHistory,
    settings = BackupSettings(
        choices = mapOf(SettingKey.THEME to SettingKey.THEME_DARK),
        flags = mapOf("show_private_space" to true),
        numbers = mapOf(SettingKey.HOME_BLOCK_OFFSET_DP to 48),
        lists = mapOf(SettingKey.ICON_PACK_PACKAGES to listOf("com.example.icons")),
    ),
    webSearch = WebSearchChoice(
        defaultEngineId = WebSearchId.DUCKDUCKGO,
        engines = listOf(
            WebSearchEngine(WebSearchId.DUCKDUCKGO, enabled = true, name = null, address = null),
            WebSearchEngine(
                id = "example",
                enabled = true,
                name = "Example",
                address = "https://example.test/search?q=${WebSearchId.PLACEHOLDER}",
            ),
            WebSearchEngine(id = "bad", enabled = true, name = "Bad", address = "not a url"),
        ),
    ),
    stored = storedData(),
)

private fun storedData(): StoredLauncherData = StoredLauncherData(
    entries = listOf(
        StoredEntry(
            identity = StoredIdentity("com.example.mail", ".Inbox", StoredProfile.PERSONAL, PROFILE_SERIAL),
            favouriteOrder = 0,
            folder = StoredFolderMembership("Everyday", 0),
            customLabel = QUOTED_LABEL,
            hiddenLevel = null,
            icon = StoredIcon("com.example.icons", "inbox"),
        ),
        StoredEntry(
            identity = StoredIdentity("com.example.work", ".Main", StoredProfile.WORK, PROFILE_SERIAL),
            favouriteOrder = 1,
            folder = null,
            customLabel = null,
            hiddenLevel = HiddenLevel.NEVER,
            icon = null,
        ),
        StoredEntry(
            identity = StoredIdentity(PRIVATE_PACKAGE, ".Secret", StoredProfile.PRIVATE, PROFILE_SERIAL),
            favouriteOrder = 2,
            folder = StoredFolderMembership("Vault", 2),
            customLabel = "Hidden",
            hiddenLevel = HiddenLevel.NEVER,
            icon = StoredIcon("com.example.icons", "secret"),
        ),
    ),
    widgets = listOf(
        StoredWidget(
            providerPackage = "com.example.weather",
            providerClass = ".WeatherWidget",
            profile = StoredProfile.PERSONAL,
            profileSerial = PROFILE_SERIAL,
            appWidgetId = WIDGET_ID,
            layout = WidgetLayout(WidgetSurface.HOME_INLINE, heightDp = 96, savedLabel = "Weather"),
        ),
        StoredWidget(
            providerPackage = PRIVATE_PACKAGE,
            providerClass = ".SecretWidget",
            profile = StoredProfile.PRIVATE,
            profileSerial = PROFILE_SERIAL,
            appWidgetId = WIDGET_ID,
            layout = WidgetLayout(WidgetSurface.WIDGET_PAGE, heightDp = 48, savedLabel = "Secret"),
        ),
    ),
    usage = listOf(
        StoredUsage(UsageKind.APP, "com.example.mail/.Inbox", StoredProfile.PERSONAL, PROFILE_SERIAL, 3, LAST_USED),
        StoredUsage(UsageKind.APP, "$PRIVATE_PACKAGE/.Secret", StoredProfile.PRIVATE, PROFILE_SERIAL, 9, LAST_USED),
    ),
    excludedFromFile = listOf(NOTIFICATION, "ROLE_HOME", "crash-report-991"),
)

private const val YEAR: Int = 2026
private const val MONTH: Int = 12
private const val DAY: Int = 12
private const val PROFILE_SERIAL: Long = 8_675_309
private const val WIDGET_ID: Int = 424_242
private const val LAST_USED: Long = 1_700_000_000_000
private const val PRIVATE_PACKAGE: String = "com.example.privatevault"
private const val NOTIFICATION: String = "otp-441122"
private const val QUOTED_LABEL: String = """Say "hi"
žluťoučký"""
private const val USAGE_HISTORY_FIELD: String = """"usageHistory""""
