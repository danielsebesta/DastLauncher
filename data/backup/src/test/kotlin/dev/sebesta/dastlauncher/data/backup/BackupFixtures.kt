package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.standardWebSearch
import org.junit.Assert.assertTrue
import java.time.LocalDate

internal fun ref(
    packageName: String,
    activityName: String = ".Main",
    profileKind: ProfileKind = ProfileKind.PERSONAL,
): AppReference = AppReference(packageName, activityName, profileKind)

internal fun installed(vararg apps: AppReference): List<InstalledApp> = apps.map { app ->
    InstalledApp(app.packageName, app.activityName, app.profileKind)
}

internal fun document(
    favourites: List<Favourite> = emptyList(),
    folders: List<BackupFolder> = emptyList(),
    renames: List<AppRename> = emptyList(),
    hiddenApps: List<HiddenApp> = emptyList(),
    popupContent: List<PopupContentOverride> = emptyList(),
    iconChoices: List<IconChoice> = emptyList(),
    widgets: List<WidgetPlacement> = emptyList(),
    settings: BackupSettings = BackupSettings(),
    webSearch: WebSearchChoice = standardWebSearch(),
    formatVersion: Int = BackupCodec.FORMAT_VERSION,
    usageHistory: List<UsageRecord>? = null,
): BackupDocument = BackupDocument(
    formatVersion = formatVersion,
    appVersion = "1.0.0",
    writtenOn = LocalDate.of(YEAR, MONTH, DAY),
    settings = settings,
    webSearch = webSearch,
    layout = BackupLayout(
        favourites = favourites,
        folders = folders,
        renames = renames,
        hiddenApps = hiddenApps,
        popupContent = popupContent,
        iconChoices = iconChoices,
        widgets = widgets,
    ),
    usageHistory = usageHistory,
)

internal fun plan(
    document: BackupDocument,
    apps: List<InstalledApp>,
    iconPacks: Set<String> = emptySet(),
    workProfile: Boolean = false,
    loaded: Boolean = true,
    selected: Set<BackupSection> = BackupSection.entries.toSet(),
    invalid: Set<BackupSection> = emptySet(),
): ImportOutcome = BackupCodec.planImport(
    ImportRequest(
        ready = BackupReady(document, invalid),
        device = DeviceSnapshot(loaded, apps, iconPacks, workProfile),
        currentSettings = document.settings,
        currentWebSearch = document.webSearch,
        currentLayout = BackupLayout(),
        currentUsage = emptyList(),
        selectedSections = selected,
    ),
)

internal fun requirePlan(outcome: ImportOutcome): ImportPlan {
    assertTrue(outcome is ImportSummary)
    return (outcome as ImportSummary).plan
}

internal fun parseText(json: String): BackupRead = BackupCodec.parse(json.encodeToByteArray())

internal const val MINIMAL_BACKUP: String =
    """{"formatName":"dastlauncher-backup","formatVersion":1,"appVersion":"1","writtenOn":"2026-12-12"}"""

private const val YEAR: Int = 2026
private const val MONTH: Int = 12
private const val DAY: Int = 12
