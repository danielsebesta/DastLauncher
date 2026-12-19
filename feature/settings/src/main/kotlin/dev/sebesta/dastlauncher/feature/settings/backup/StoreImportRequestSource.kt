package dev.sebesta.dastlauncher.feature.settings.backup

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.ShortcutResolver
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.ImportRequest
import dev.sebesta.dastlauncher.data.backup.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind

/**
 * The live [ImportRequest]: what a restore meets on this phone. The installed apps come from the app index (its
 * private entries are never in it), the current settings, layout and usage from [StoreBackupReader], and the icon
 * packs from the packs installed on the phone plus the packs in use.
 *
 * A clone profile is a [BackupProfileKind.WORK] here, as everywhere a backup names a profile: the format holds
 * only personal and work.
 */
internal class StoreImportRequestSource @Inject constructor(
    private val reader: StoreBackupReader,
    private val appIndex: AppIndexRepository,
    private val shortcutResolver: ShortcutResolver,
    private val launcherSettings: LauncherSettingsStore,
    @ApplicationContext private val context: Context,
) : ImportRequestSource {
    override suspend fun importRequest(ready: BackupReady, selected: Set<BackupSection>): ImportRequest =
        ImportRequest(
            ready = ready,
            device = device(ready),
            currentSettings = reader.backupSettings(),
            currentWebSearch = reader.webSearch(),
            currentLayout = reader.layout(),
            currentUsage = reader.usage(),
            selectedSections = selected,
        )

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
            workProfilePresent = index.profiles.any { profile ->
                profile.kind == ModelProfileKind.Work || profile.kind == ModelProfileKind.Clone
            },
        )
    }

    /**
     * Every installed icon pack, plus the packs in use (which a scan can miss while a pack is being replaced). The
     * discovery asks the system for the packs' public signature actions, as the icon pack spec names them; a scan
     * that fails reads as no packs beyond the ones in use, so an icon choice is skipped rather than invented.
     */
    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private suspend fun installedIconPacks(): Set<String> {
        val inUse = launcherSettings.iconPacks.first().toSet()
        val discovered = try {
            withContext(Dispatchers.IO) { queryInstalledPacks() }
        } catch (failure: RuntimeException) {
            emptySet()
        }
        return discovered + inUse
    }

    private fun queryInstalledPacks(): Set<String> {
        val packageManager = context.packageManager
        val intents = PACK_SIGNATURES.flatMap { signature ->
            listOf(Intent(signature), Intent(Intent.ACTION_MAIN).addCategory(signature))
        }
        return intents
            .flatMap { intent -> query(intent, packageManager) }
            .map { resolveInfo -> resolveInfo.activityInfo.packageName }
            .toSet()
    }

    // The queries this needs are declared in data/icons' manifest (the same six signature intents); a library
    // lint run sees only this module's own manifest, which declares none.
    @SuppressLint("QueryPermissionsNeeded")
    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private fun query(intent: Intent, packageManager: PackageManager): List<android.content.pm.ResolveInfo> = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }
    } catch (failure: RuntimeException) {
        emptyList()
    }

    private companion object {
        // The icon pack spec's signature strings: the public interface packs declare themselves with.
        val PACK_SIGNATURES: List<String> = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.gau.go.launcherex.theme",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "app.lawnchair.icons.THEMED_ICON",
        )
    }
}
