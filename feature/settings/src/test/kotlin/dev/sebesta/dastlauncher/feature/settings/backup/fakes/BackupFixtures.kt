package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import dev.sebesta.dastlauncher.data.backup.BackupLayout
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

/** The values a test exports, and the phone an import meets, without a store in sight. */
internal object BackupFixtures {
    val writtenOn: LocalDate = LocalDate.of(2026, 12, 13)

    const val APP_VERSION: String = "0.9.0"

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
        stored = StoredLauncherData(),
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

/** Answers every export with [BackupFixtures]' values, dated the day it was asked for. */
internal class FakeExportRequests : ExportRequestSource {
    var writtenOn: LocalDate? = null
        private set

    override suspend fun exportRequest(writtenOn: LocalDate): ExportRequest {
        this.writtenOn = writtenOn
        return BackupFixtures.exportRequest(writtenOn)
    }
}

/** Builds the plan request over [device], so a test can refuse an import the way an unloaded app index is refused. */
internal class FakeImportRequests(private val device: DeviceSnapshot = BackupFixtures.device) : ImportRequestSource {
    var selected: Set<BackupSection>? = null
        private set

    override suspend fun importRequest(ready: BackupReady, selected: Set<BackupSection>): ImportRequest {
        this.selected = selected
        return BackupFixtures.importRequest(ready, selected, device)
    }
}

/** Keeps the plans a restore confirmed, and can fail the way a store fails. */
internal class FakeBackupApplier : BackupApplier {
    val applied = mutableListOf<ImportPlan>()

    var failure: Throwable? = null

    override suspend fun apply(plan: ImportPlan) {
        failure?.let { throw it }
        applied += plan
    }
}
