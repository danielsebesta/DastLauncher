package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import dev.sebesta.dastlauncher.data.backup.BackupLayout
import dev.sebesta.dastlauncher.data.backup.BackupMode
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.ExportRequest
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.ImportRequest
import dev.sebesta.dastlauncher.data.backup.InstalledApp
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.StoredLauncherData
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchId
import dev.sebesta.dastlauncher.feature.settings.backup.BackupApplier
import dev.sebesta.dastlauncher.feature.settings.backup.ExportRequestSource
import dev.sebesta.dastlauncher.feature.settings.backup.ImportRequestSource
import java.time.LocalDate

internal object BackupFixtures {
    val writtenOn: LocalDate = LocalDate.of(2026, 12, 13)

    const val APP_VERSION: String = "0.9.0"

    const val NFC_TAG_ID: String = "04a1b2c3d4e5f6"

    val settings: BackupSettings = BackupSettings(
        choices = mapOf(
            SettingKey.THEME to SettingKey.THEME_DARK,
            SettingKey.THUMB_SIDE to SettingKey.THUMB_LEFT,
        ),
        numbers = mapOf(SettingKey.HOME_DIM_PERCENT to 40),
    )

    val currentSettings: BackupSettings = BackupSettings()

    val webSearch: WebSearchChoice = WebSearchChoice(
        defaultEngineId = WebSearchId.DUCKDUCKGO,
        engines = emptyList(),
    )

    val currentWebSearch: WebSearchChoice = WebSearchChoice(
        defaultEngineId = WebSearchId.SYSTEM,
        engines = emptyList(),
    )

    val device: DeviceSnapshot = DeviceSnapshot(
        appIndexLoaded = true,
        installedApps = listOf(
            InstalledApp("com.example.phone", "com.example.phone.Dialer", ProfileKind.PERSONAL),
        ),
        installedIconPacks = emptySet(),
        workProfilePresent = false,
    )

    val emptyDevice: DeviceSnapshot = DeviceSnapshot(
        appIndexLoaded = false,
        installedApps = emptyList(),
        installedIconPacks = emptySet(),
        workProfilePresent = false,
    )

    fun exportRequest(writtenOn: LocalDate): ExportRequest = ExportRequest(
        appVersion = APP_VERSION,
        writtenOn = writtenOn,
        includeUsageHistory = false,
        settings = settings,
        webSearch = webSearch,
        stored = StoredLauncherData(modes = listOf(BackupMode("car", "Car", nfcTagId = NFC_TAG_ID))),
    )

    fun importRequest(
        ready: BackupReady,
        selected: Set<BackupSection>,
        device: DeviceSnapshot = this.device,
    ): ImportRequest = ImportRequest(
        ready = ready,
        device = device,
        currentSettings = currentSettings,
        currentWebSearch = currentWebSearch,
        currentLayout = BackupLayout(),
        currentUsage = emptyList(),
        selectedSections = selected,
    )
}

internal class FakeExportRequests : ExportRequestSource {
    var failure: Exception? = null
    var writtenOn: LocalDate? = null
        private set

    override suspend fun exportRequest(writtenOn: LocalDate): ExportRequest {
        failure?.let { throw it }
        this.writtenOn = writtenOn
        return BackupFixtures.exportRequest(writtenOn)
    }
}

internal class FakeImportRequests(private val device: DeviceSnapshot = BackupFixtures.device) : ImportRequestSource {
    var selected: Set<BackupSection>? = null
        private set

    override suspend fun importRequest(ready: BackupReady, selected: Set<BackupSection>): ImportRequest {
        this.selected = selected
        return BackupFixtures.importRequest(ready, selected, device)
    }
}

internal class FakeBackupApplier : BackupApplier {
    val applied = mutableListOf<ImportPlan>()

    var failure: Throwable? = null

    var onApply: suspend () -> Unit = {}

    override suspend fun apply(plan: ImportPlan) {
        failure?.let { throw it }
        onApply()
        applied += plan
    }
}
