package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.ShortcutResolver
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.IconNotation
import dev.sebesta.dastlauncher.data.backup.IconNotationReader
import dev.sebesta.dastlauncher.data.backup.ImportRequest
import dev.sebesta.dastlauncher.data.backup.InstalledApp
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.choice.IconChoiceNotation
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind

internal class StoreImportRequestSource @Inject constructor(
    private val reader: StoreBackupReader,
    private val appIndex: AppIndexRepository,
    private val shortcutResolver: ShortcutResolver,
    private val launcherSettings: LauncherSettingsStore,
    private val iconPacks: InstalledIconPackCatalog,
) : ImportRequestSource {
    override suspend fun importRequest(ready: BackupReady, selected: Set<BackupSection>): ImportRequest {
        reader.requireLoaded()
        return ImportRequest(
            ready = ready,
            device = device(ready),
            currentSettings = reader.backupSettings(),
            currentWebSearch = reader.webSearch(),
            currentLayout = reader.layout(),
            currentUsage = reader.usage(),
            selectedSections = selected,
        )
    }

    private suspend fun device(ready: BackupReady): DeviceSnapshot {
        val index = appIndex.index.value
        return DeviceSnapshot(
            liveShortcuts = liveListedShortcuts(ready.document, shortcutResolver, index.profiles),
            appIndexLoaded = index.status == AppIndexStatus.Ready,
            installedApps = index.entries.mapNotNull { entry ->
                val kind = when (entry.profileKind) {
                    ModelProfileKind.Personal -> BackupProfileKind.PERSONAL
                    ModelProfileKind.Work, ModelProfileKind.Clone -> BackupProfileKind.WORK
                    ModelProfileKind.Private -> return@mapNotNull null
                }
                InstalledApp(entry.id.packageName, entry.id.activityName, kind)
            },
            installedIconPacks = installedIconPacks(),
            iconNotations = IconNotationReader(::readIconNotation),
            workProfilePresent = index.profiles.any { profile ->
                profile.kind == ModelProfileKind.Work || profile.kind == ModelProfileKind.Clone
            },
        )
    }

    private fun readIconNotation(notation: String): IconNotation? =
        IconChoiceNotation.read(notation)?.let { choice ->
            IconNotation(packPackage = (choice as? PerAppIconChoice.PackDrawable)?.packPackage)
        }

    private suspend fun installedIconPacks(): Set<String> {
        iconPacks.refreshCatalog()
        return iconPacks.installedIconPacks.value.map { it.packageName }.toSet() + launcherSettings.iconPacks.first()
    }
}
