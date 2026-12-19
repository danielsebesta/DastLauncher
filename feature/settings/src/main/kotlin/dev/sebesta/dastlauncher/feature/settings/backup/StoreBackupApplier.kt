package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppliedBackup
import dev.sebesta.dastlauncher.data.backup.AppliedExtras
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.BackupLayout
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.ExportRequest
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.ImportCounts
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.StoredLauncherData
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.HiddenLevel
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.media.MusicAppPackageWriter
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.preferences.SearchPreferences
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.AppVersionSource
import dev.sebesta.dastlauncher.feature.settings.modes.ModesBackupBridge
import dev.sebesta.dastlauncher.feature.settings.modes.ModesImportReport
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind
import dev.sebesta.dastlauncher.data.backup.HiddenApp as BackupHiddenApp
import dev.sebesta.dastlauncher.data.backup.HiddenLevel as BackupHiddenLevel
import dev.sebesta.dastlauncher.data.backup.PopupContentBlock as BackupPopupContentBlock
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride as BackupPopupContentOverride
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement as BackupWidgetPlacement
import dev.sebesta.dastlauncher.data.backup.WidgetSurface as BackupWidgetSurface
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

/**
 * Writes a confirmed [ImportPlan] into the live stores, section by section, and nothing else (rules 56 and 58).
 *
 * Before anything is written it keeps the rule-59 copy of the current state (in the undo copy store, for "Undo
 * last import"; the page has no Undo action yet, so the copy is kept and not consumed here) and captures the same
 * state in memory. A write that fails re-applies the captured sections that were attempted and then rethrows, so
 * the page reports that nothing changed. That rollback is best-effort, not a transaction across the settings
 * store, the library and the widget store, and it is the most these stores' APIs can promise.
 *
 * What has no live store is not written, and is not silently counted as written by this applier:
 * - Icon choices: no persistent per-app icon choice store exists, so the section has nowhere to go.
 * - Usage history: the launch history can be cleared and appended to, but cannot restore a score and a last-used
 *   moment, and the search usage store exposes neither enumeration nor a setter. Fabricating records would
 *   corrupt the ranking the history exists for.
 * - Settings keys with no live setter (the glance search button and weather package, the calendar and weather
 *   targets, the search-source and notification values, the included-usage switch, onboarding finished): the
 *   codec has already resolved them, and they are ignored here.
 * - Custom web engines: the web engine repository keeps only the chosen built-in engine, so only its id is
 *   selected.
 * - Widget host fields: only an app-sheet placement can sit inside a popup, so a host app key on any other
 *   surface reads as none. A restored placement keeps its provider, profile, surface, height, label, stack
 *   membership, the full-width, fill-screen and replace-clock flags, the popup owner and order, and starts as a
 *   placeholder (rule 60) with no device widget id. Stack membership becomes a real stack row again, with the same
 *   members in the same page order.
 * - Empty folders: the library never holds an empty folder, so a folder whose apps were all skipped is not
 *   created.
 *
 * A library write the store refuses (an `false` answer, for example for an app already present) fails the section
 * like a thrown error, so nothing is half-applied without the rollback above seeing it.
 *
 * Modes are replace-all like the listed registry, applied last. The file's modes carry no wallpaper
 * reference, no NFC tag id and no manual pin, so a restored phone starts automatic; the rollback
 * snapshot is the one place the exact previous modes (wallpaper and tag bindings included) and pin
 * are kept, in memory only, never serialised into the undo copy.
 */
@Suppress("TooManyFunctions")
internal class StoreBackupApplier @Inject constructor(
    private val settings: SettingsRepository,
    private val launcherSettings: LauncherSettingsStore,
    private val searchPreferences: SearchPreferences,
    private val webEngines: WebEngineRepository,
    private val library: LibraryStore,
    private val widgetPlacements: WidgetPlacementStore,
    private val appIndex: AppIndexRepository,
    private val reader: StoreBackupReader,
    private val undoCopy: BackupUndoCopyStore,
    private val appVersion: AppVersionSource,
    private val glancePreferences: MutableGlancePreferences,
    private val musicAppPackages: MusicAppPackageWriter,
    private val usageBreakerPause: UsageBreakerPauseSettings,
    private val shortcutRepository: ShortcutRepository,
    private val modesStore: ModesStore,
    private val modesOverride: ModesOverrideStore,
) : BackupApplier {
    /** Counts of the last modes replace, for the report and tests; counts only, never names. */
    internal var lastModesImportReport: ModesImportReport? = null
        private set

    private val listedShortcuts = ListedShortcutBackupApplier(library, ::reportPinnedSet)

    // One restore at a time: two confirmed plans interleaving their clear-then-add writes could
    // leave a mix of both, and one rollback could overwrite the other restore.
    private val applyMutex = Mutex()

    @Suppress("TooGenericExceptionCaught")
    override suspend fun apply(plan: ImportPlan): Unit = applyMutex.withLock {
        val before = capture()
        undoCopy.save(undoBytes(before))
        val attempted = mutableSetOf<BackupSection>()
        try {
            applySectionsOf(plan, attempted)
        } catch (cancelled: CancellationException) {
            // Cancellation is a write failure like any other: the sections already attempted are
            // rolled back before the cancellation propagates, or the page would report that
            // nothing changed over a half-applied restore.
            withContext(NonCancellable) { rollback(before, attempted, cancelled) }
            throw cancelled
        } catch (failure: Exception) {
            rollback(before, attempted, failure)
            throw failure
        }
    }

    private suspend fun applySectionsOf(plan: ImportPlan, attempted: MutableSet<BackupSection>) {
        if (plan.applied.settings != null) {
            attempted += BackupSection.SETTINGS
            applySettings(plan)
        }
        if (plan.applied.favourites != null || plan.applied.folders != null) {
            attempted += BackupSection.FAVOURITES_AND_FOLDERS
            // Clearing listed placements here is part of the listed section's replacement, so a
            // failure before that section runs still rolls the registry placements back.
            if (plan.applied.listedShortcuts != null) attempted += BackupSection.LISTED_SHORTCUTS
            applyFavouritesAndFolders(
                plan.applied.favourites.orEmpty(),
                plan.applied.folders.orEmpty(),
                replaceListed = plan.applied.listedShortcuts != null,
            )
        }
        if (plan.applied.renames != null) {
            attempted += BackupSection.RENAMES
            applyRenames(plan.applied.renames.orEmpty())
        }
        if (plan.applied.hiddenApps != null) {
            attempted += BackupSection.HIDDEN_APPS
            applyHidden(plan.applied.hiddenApps.orEmpty())
        }
        if (plan.applied.popupContent != null) {
            attempted += BackupSection.POPUP_CONTENT
            applyPopupContent(plan.applied.popupContent.orEmpty())
        }
        if (plan.extras.widgets != null) {
            attempted += BackupSection.WIDGETS
            applyWidgets(plan.extras.widgets.orEmpty())
        }
        // Last: favourites/folders clear listed placements with the app rows they replace, and
        // this section is what puts the file's listed placements back.
        if (plan.applied.listedShortcuts != null) {
            attempted += BackupSection.LISTED_SHORTCUTS
            listedShortcuts.apply(plan.applied.listedShortcuts.orEmpty())
        }
        // Last, after listed: modes name favourites/hidden overlays, not rows, so nothing above
        // depends on them, and a failure above leaves the phone's modes (and pin) untouched.
        if (plan.applied.modes != null) {
            attempted += BackupSection.MODES
            applyModes(plan)
        }
    }

    /**
     * Replace-all through the bridge: private entries were dropped at decode and are dropped again
     * by the storage codec, entries for uninstalled apps are kept and counted, and the manual pin
     * is cleared because a pin is never imported (a restored phone starts automatic).
     */
    private suspend fun applyModes(plan: ImportPlan) {
        val installed = appIndex.index.value.entries.mapNotNull { entry ->
            val profile = when (entry.profileKind) {
                ModelProfileKind.Personal -> "personal"

                ModelProfileKind.Work, ModelProfileKind.Clone -> "work"

                // Fail-closed: a private entry is never an installed key a mode can match.
                ModelProfileKind.Private -> return@mapNotNull null
            }
            "${entry.id.packageName}/${entry.id.activityName}/$profile"
        }.toSet()
        val (modes, report) = ModesBackupBridge.importModes(plan.applied.modes.orEmpty(), installed)
        modesStore.replaceAll(modes)
        modesOverride.setManualModeId(null)
        lastModesImportReport = report
    }

    /**
     * Reports the complete pinned set of [key]'s package and profile to the platform (app-popup
     * rule 51). The owning entry may be gone, so the profile is found by kind, a real work
     * profile before a clone; a profile this phone does not have needs no report.
     */
    private suspend fun reportPinnedSet(key: ShortcutKey, pinnedIds: Set<String>) {
        val wanted = when (key.profile) {
            LibraryProfileKind.Personal -> listOf(ModelProfileKind.Personal)
            LibraryProfileKind.Work -> listOf(ModelProfileKind.Work, ModelProfileKind.Clone)
            LibraryProfileKind.Private -> return
        }
        val profiles = appIndex.index.value.profiles
        val serial = wanted.firstNotNullOfOrNull { wantedKind ->
            profiles.firstOrNull { profile -> profile.kind == wantedKind }?.serial
        } ?: return
        shortcutRepository.reportPinnedSet(AppEntryId(key.packageName, "", serial), pinnedIds.toList())
    }

    private suspend fun applySettings(plan: ImportPlan) {
        val backupSettings = plan.applied.settings ?: return
        settings.setTheme(BackupSettingsMapping.themeOf(backupSettings))
        settings.setAccent(BackupSettingsMapping.accentOf(backupSettings))
        backupSettings.numbers[SettingKey.HOME_DIM_PERCENT]?.let { settings.setWallpaperDim(it) }
        backupSettings.numbers[SettingKey.HOME_BLOCK_OFFSET_DP]?.let { settings.setHomeBlockOffset(it) }
        settings.setIconShape(AppIconShape.fromKey(backupSettings.texts[SettingKey.ICON_SHAPE]))
        settings.setFont(BackupSettingsMapping.fontOf(backupSettings))
        applyFontChoice(backupSettings)
        settings.setFontSize(BackupSettingsMapping.fontSizeOf(backupSettings))
        settings.setThemedIcons(BackupSettingsMapping.themedIconsOf(backupSettings))
        settings.setIconTweaks(BackupSettingsMapping.iconTweaksOf(backupSettings))
        settings.setMaterialSymbolsDefault(backupSettings.materialSymbolsDefault())
        settings.setUnknownAppIconFallback(BackupSettingsMapping.unknownAppIconFallbackOf(backupSettings))
        applyHomeChoices(backupSettings)
        backupSettings.lists[SettingKey.ICON_PACK_PACKAGES]?.let { launcherSettings.setIconPacks(it) }
        backupSettings.flags[SettingKey.NOTIFICATION_RESPECT_DND]?.let { launcherSettings.setRespectDoNotDisturb(it) }
        settings.setSummarySchedule(BackupSettingsMapping.summaryScheduleOf(backupSettings))
        backupSettings.flags[SettingKey.SEARCH_LAUNCH_SINGLE_MATCH]?.let { searchPreferences.setAutoLaunch(it) }
        settings.setGestures(BackupSettingsMapping.gesturesOf(backupSettings))
        glancePreferences.setClockTapAction(GlanceTapBackupMapping.clockTapActionOf(backupSettings))
        glancePreferences.setDateTapAction(GlanceTapBackupMapping.dateTapActionOf(backupSettings))
        glancePreferences.setClockStyle(GlanceClockStyleBackupMapping.fromWire(backupSettings))
        glancePreferences.setBatteryMode(GlanceBatteryBackupMapping.fromWire(backupSettings))
        backupSettings.flags[SettingKey.GLANCE_NEXT_EVENT]?.let { glancePreferences.setNextEvent(it) }
        backupSettings.flags[SettingKey.GLANCE_NEXT_ALARM]?.let { glancePreferences.setNextAlarm(it) }
        backupSettings.flags[SettingKey.GLANCE_SHOW_TIMER]?.let { glancePreferences.setShowRunningTimer(it) }
        backupSettings.flags[SettingKey.GLANCE_WEATHER]?.let { glancePreferences.setWeather(it) }
        backupSettings.lists[SettingKey.MUSIC_APP_PACKAGES]?.let { musicAppPackages.replaceMarkedPackages(it.toSet()) }
        backupSettings.numbers[SettingKey.USAGE_BREAKER_PAUSE_SECONDS]
            ?.let { usageBreakerPause.setPauseLength(it.seconds) }
        plan.applied.webSearch?.let { webEngines.select(it.defaultEngineId) }
    }

    /**
     * The font file itself never travels in a backup (parity C8): a file that says "custom" keeps the reference
     * this install already stores, and only while its file is still there — a restore without the font reads as
     * the bundled or system default. Every other font choice drops the reference and its file.
     */
    private suspend fun applyFontChoice(backupSettings: BackupSettings) {
        val keep = BackupSettingsMapping.fontIsCustom(backupSettings)
        settings.setCustomFont(if (keep) settings.appearance.first().customFont else null)
    }

    /** The home-page choices: thumb side, the rail tick, favourite labels, status bar, the Dast Button, rotation. */
    private suspend fun applyHomeChoices(backupSettings: BackupSettings) {
        settings.setThumbSide(
            when (backupSettings.choices[SettingKey.THUMB_SIDE]) {
                SettingKey.THUMB_LEFT -> ThumbSide.Left
                else -> ThumbSide.Right
            },
        )
        backupSettings.flags[SettingKey.SHOW_LABELS]?.let { settings.setShowFavouriteLabels(it) }
        backupSettings.flags[SettingKey.RAIL_HAPTIC_TICK]?.let { settings.setTickPerLetter(it) }
        backupSettings.flags[SettingKey.HIDE_STATUS_BAR]?.let { settings.setHideStatusBar(it) }
        settings.setDastButton(DastButtonBackupMapping.fromBackup(backupSettings))
        backupSettings.choices[SettingKey.HOME_ROTATION]?.let { wire ->
            settings.setHomeRotation(
                when (wire) {
                    SettingKey.ROTATION_PORTRAIT_ONLY -> HomeRotation.PortraitOnly
                    else -> HomeRotation.FollowSystem
                },
            )
        }
    }

    /** Replaces favourites and folders together: clear the rows, then add the planned rows in their order. */
    private suspend fun applyFavouritesAndFolders(
        favourites: List<Favourite>,
        folders: List<BackupFolder>,
        replaceListed: Boolean = false,
    ) {
        // Only rows this restore carries are replaced. Private Space rows and pinned shortcuts
        // that are not listed are never in a backup, so deleting them would lose them for good.
        // Listed placements are cleared only when the listed section itself is being replaced;
        // that section, applied last, puts the file's placements back.
        val listed = if (replaceListed) library.listedShortcuts.first().toSet() else emptySet()
        for (folder in library.folders.first()) {
            if (folder.members.all { member -> member.inBackupScope(listed) }) {
                requireWritten(library.deleteFolder(folder.id))
            }
        }
        for (target in currentFavouriteTargets(listed)) {
            requireWritten(library.removeFavourite(target))
        }
        // Shortcut favourites stay: currentFavouriteTargets only names app rows in backup scope.
        for (row in mergedRows(favourites, folders)) {
            when (row) {
                is Row.AppRow -> requireWritten(library.addFavourite(LibraryTarget.App(row.app.toLibraryKey())))
                is Row.FolderRow -> addFolder(row.folder)
            }
        }
    }

    private suspend fun addFolder(folder: BackupFolder) {
        val first = folder.items.firstOrNull() ?: return
        val folderId = library.createFolder(folder.name, LibraryTarget.App(first.toLibraryKey()))
            ?: throw IllegalStateException(WRITE_REFUSED)
        for (member in folder.items.drop(1)) {
            requireWritten(library.addFolderMember(folderId, LibraryTarget.App(member.toLibraryKey())))
        }
    }

    /** Replaces the custom labels: clear every current one, then set the planned ones. */
    private suspend fun applyRenames(renames: List<dev.sebesta.dastlauncher.data.backup.AppRename>) {
        for (label in library.customLabels.first()) {
            val target = label.target
            if (target is LibraryTarget.App && target.key.inBackupScope()) {
                requireWritten(library.rename(target, ""))
            }
        }
        for (rename in renames) {
            requireWritten(library.rename(LibraryTarget.App(rename.app.toLibraryKey()), rename.label))
        }
    }

    /** Replaces the hidden apps: show every currently hidden app, then hide the planned ones. */
    private suspend fun applyHidden(hiddenApps: List<BackupHiddenApp>) {
        for (hidden in library.hiddenApps.first()) {
            if (hidden.key.inBackupScope()) {
                requireWritten(library.setHiddenLevel(hidden.key, HiddenLevel.Shown))
            }
        }
        for (hidden in hiddenApps) {
            requireWritten(library.setHiddenLevel(hidden.app.toLibraryKey(), hidden.level.toLibraryLevel()))
        }
    }

    /** Replaces the popup content overrides: clear every current one, then set the planned ones. */
    private suspend fun applyPopupContent(overrides: List<BackupPopupContentOverride>) {
        for (current in library.popupContent.first()) {
            if (current.key.inBackupScope()) {
                requireWritten(library.setPopupContent(current.key, emptySet()))
            }
        }
        for (choice in overrides) {
            val hidden = choice.hidden.map { it.toLibraryBlock() }.toSet()
            requireWritten(library.setPopupContent(choice.app.toLibraryKey(), hidden))
        }
    }

    /**
     * Replaces the placements with committed placeholders without a device widget id (rule 60, widgets spec rule 27).
     * They are saved directly, never through `commit`, which keeps one placement per surface. A pending row would be
     * hidden and swept on the next cold start, so these are not pending. Each surface is renumbered 0, 1, 2... in
     * the order of the file's `sortOrder` (ties keep file order), so the stored order is dense and stable. A stack
     * keeps one outer position shared by its members, is dissolved when fewer than two widgets claim it, and is
     * rebuilt as a stack row by the store, which alone can write one.
     */
    private suspend fun applyWidgets(widgets: List<BackupWidgetPlacement>) {
        for (placement in widgetPlacements.list()) {
            // Pending placements are mid-bind and Private Space placements are never in a backup;
            // neither is this restore's to delete.
            if (!placement.isPendingConfig && placement.profileKind != WidgetProfileKind.PrivateSpace) {
                widgetPlacements.delete(placement.uuid)
            }
        }
        val profiles = appIndex.index.value.profiles
        widgets.groupBy { it.layout.surface to it.restoredHostAppKey() }.values.forEach { onSurface ->
            restoreSurfaceWidgets(onSurface, profiles)
        }
    }

    private suspend fun restoreSurfaceWidgets(
        widgets: List<BackupWidgetPlacement>,
        profiles: List<AppProfile>,
    ) {
        val sorted = widgets.withIndex()
            .sortedWith(
                compareBy<IndexedValue<BackupWidgetPlacement>> { it.value.layout.sortOrder }
                    .thenBy { it.index },
            )
        val stackSizes = sorted.mapNotNull { it.value.restoredStackId() }
            .groupingBy { it }
            .eachCount()
        val liveStackIds = stackSizes.filterValues { it >= MIN_STACK_MEMBERS }.keys
        val resolved = sorted.map { indexed ->
            indexed to indexed.value.restoredStackId()?.takeIf { it in liveStackIds }
        }
        val stacks = resolved.mapNotNull { (indexed, stackId) -> stackId?.let { indexed to it } }
            .groupBy({ it.second }, { it.first })
            .map { (stackId, members) ->
                val orderedMembers = members.sortedWith(
                    compareBy<IndexedValue<BackupWidgetPlacement>> { it.value.layout.stackOrder }
                        .thenBy { it.index },
                )
                WidgetRestoreGroup(
                    sortKey = members.minOf { it.value.layout.sortOrder },
                    firstIndex = members.minOf { it.index },
                    stackId = stackId,
                    members = orderedMembers,
                )
            }
        val singles = resolved.filter { it.second == null }.map { (indexed, _) ->
            WidgetRestoreGroup(
                sortKey = indexed.value.layout.sortOrder,
                firstIndex = indexed.index,
                stackId = null,
                members = listOf(indexed),
            )
        }
        (singles + stacks)
            .sortedWith(compareBy({ it.sortKey }, { it.firstIndex }))
            .forEachIndexed { order, group ->
                val restored = group.members.map { member ->
                    val widget = member.value
                    val placeholder = widget.toPlaceholder(
                        sortOrder = order,
                        profileSerial = profileSerialOf(widget.profileKind, profiles),
                    )
                    widgetPlacements.save(placeholder)
                    placeholder.uuid
                }
                // The file names a stack but no stack row travels with it, so the store builds the row from the
                // members it just restored, in their page order.
                if (group.stackId != null) widgetPlacements.createStack(restored)
            }
    }

    private suspend fun currentFavouriteTargets(listed: Set<ShortcutKey>): List<LibraryTarget> =
        library.favourites.first().mapNotNull { item ->
            when (item) {
                is dev.sebesta.dastlauncher.data.library.FavouriteItem.App ->
                    if (item.key.inBackupScope()) LibraryTarget.App(item.key) else null

                is dev.sebesta.dastlauncher.data.library.FavouriteItem.Shortcut ->
                    if (item.key in listed) LibraryTarget.Shortcut(item.key) else null

                is dev.sebesta.dastlauncher.data.library.FavouriteItem.Folder -> null
            }
        }

    private suspend fun capture(): Snapshot = Snapshot(
        stored = reader.stored(),
        settings = reader.backupSettings(),
        webSearch = reader.webSearch(),
        layout = reader.layout(),
        // Exact previous modes and pin, in memory only: the backup shape in [Snapshot.layout]
        // has no wallpaper/NFC field, so rolling back from it would silently unbind both.
        modes = modesStore.modes.first(),
        manualModeId = modesOverride.manualModeId.first(),
    )

    /** The rule-59 copy of [before], as one backup document of the current state (usage excluded, as on export). */
    private fun undoBytes(before: Snapshot): ByteArray {
        val request = ExportRequest(
            appVersion = appVersion.versionName(),
            writtenOn = LocalDate.now(),
            includeUsageHistory = false,
            settings = before.settings,
            webSearch = before.webSearch,
            stored = before.stored,
        )
        return BackupCodec.serialise(BackupCodec.export(request)).encodeToByteArray()
    }

    /**
     * Best-effort restore of the attempted sections from [before]; every other failure is suppressed onto [failure].
     */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun rollback(before: Snapshot, attempted: Set<BackupSection>, failure: Exception) {
        val restore = restorePlanOf(before)
        // Listed placements are restored after favourites/folders, as in the forward apply;
        // modes last, with the exact snapshot (bindings and pin), not the backup shape.
        val order = { section: BackupSection ->
            when (section) {
                BackupSection.LISTED_SHORTCUTS -> 1
                BackupSection.MODES -> 2
                else -> 0
            }
        }
        for (section in attempted.sortedBy(order)) {
            try {
                if (section == BackupSection.MODES) {
                    modesStore.replaceAll(before.modes)
                    modesOverride.setManualModeId(before.manualModeId)
                } else {
                    applySection(section, restore)
                }
            } catch (rollbackFailure: Exception) {
                failure.addSuppressed(rollbackFailure)
            }
        }
    }

    private suspend fun applySection(section: BackupSection, plan: ImportPlan) {
        when (section) {
            BackupSection.SETTINGS -> applySettings(plan)

            BackupSection.FAVOURITES_AND_FOLDERS -> applyFavouritesAndFolders(
                plan.applied.favourites.orEmpty(),
                plan.applied.folders.orEmpty(),
                replaceListed = plan.applied.listedShortcuts != null,
            )

            BackupSection.RENAMES -> applyRenames(plan.applied.renames.orEmpty())

            BackupSection.HIDDEN_APPS -> applyHidden(plan.applied.hiddenApps.orEmpty())

            BackupSection.POPUP_CONTENT -> applyPopupContent(plan.applied.popupContent.orEmpty())

            BackupSection.WIDGETS -> applyWidgets(plan.extras.widgets.orEmpty())

            BackupSection.LISTED_SHORTCUTS -> listedShortcuts.apply(plan.applied.listedShortcuts.orEmpty())

            // Rollback handles MODES from the exact snapshot; this branch is only for completeness
            // if a future caller routes a plan through here.
            BackupSection.MODES -> applyModes(plan)

            BackupSection.ICON_CHOICES, BackupSection.USAGE_HISTORY -> Unit
        }
    }

    private fun restorePlanOf(before: Snapshot): ImportPlan = ImportPlan(
        warnings = emptyList(),
        counts = ImportCounts(missingApps = 0, missingIconPacks = 0, missingWorkProfiles = 0),
        skipped = emptyList(),
        invalidSections = emptySet(),
        applied = AppliedBackup(
            settings = before.settings,
            webSearch = before.webSearch,
            favourites = before.layout.favourites,
            folders = before.layout.folders,
            renames = before.layout.renames,
            hiddenApps = before.layout.hiddenApps,
            popupContent = before.layout.popupContent,
            iconChoices = null,
            listedShortcuts = before.layout.listedShortcuts,
            modes = before.layout.modes,
        ),
        extras = AppliedExtras(
            widgets = before.layout.widgets,
            usageHistory = null,
            repairs = emptyList(),
            changedCounts = emptyMap(),
        ),
    )

    private data class Snapshot(
        val stored: StoredLauncherData,
        val settings: BackupSettings,
        val webSearch: WebSearchChoice,
        val layout: BackupLayout,
        /** Exact modes before the restore, bindings included; memory only, never serialised. */
        val modes: List<LauncherMode>,
        val manualModeId: String?,
    )

    private sealed interface Row {
        val order: Int

        data class AppRow(val app: AppReference, override val order: Int) : Row

        data class FolderRow(val folder: BackupFolder, override val order: Int) : Row
    }

    private companion object {
        /** The favourite rows and folder rows of a section merged by their orders, the order they are written in. */
        fun mergedRows(favourites: List<Favourite>, folders: List<BackupFolder>): List<Row> =
            (favourites.map { Row.AppRow(it.app, it.order) } + folders.map { Row.FolderRow(it, it.order) })
                .sortedBy { it.order }
    }
}

private const val WRITE_REFUSED: String = "A library write was refused while restoring a backup"
private const val MIN_STACK_MEMBERS = 2

/** Personal and work app rows are what a backup carries; Private Space rows are never its to touch. */
private fun AppKey.inBackupScope(): Boolean = profile != LibraryProfileKind.Private

private fun FolderMember.inBackupScope(listed: Set<ShortcutKey> = emptySet()): Boolean = when (this) {
    is FolderMember.App -> key.inBackupScope()
    is FolderMember.Shortcut -> key in listed
}

private fun requireWritten(written: Boolean) {
    if (!written) throw IllegalStateException(WRITE_REFUSED)
}

private fun AppReference.toLibraryKey(): AppKey = AppKey(
    packageName = packageName,
    activityClass = activityName,
    profile = when (profileKind) {
        BackupProfileKind.PERSONAL -> LibraryProfileKind.Personal
        BackupProfileKind.WORK -> LibraryProfileKind.Work
    },
)

private fun BackupPopupContentBlock.toLibraryBlock(): PopupContentBlock = when (this) {
    BackupPopupContentBlock.WIDGET -> PopupContentBlock.Widget
    BackupPopupContentBlock.NOTIFICATIONS -> PopupContentBlock.Notifications
    BackupPopupContentBlock.SHORTCUTS -> PopupContentBlock.Shortcuts
}

private fun BackupHiddenLevel.toLibraryLevel(): HiddenLevel = when (this) {
    BackupHiddenLevel.SEARCH_ONLY -> HiddenLevel.SearchOnly
    BackupHiddenLevel.NEVER -> HiddenLevel.Never
}

private data class WidgetRestoreGroup(
    val sortKey: Int,
    val firstIndex: Int,
    val stackId: String?,
    val members: List<IndexedValue<BackupWidgetPlacement>>,
)

private fun profileSerialOf(
    kind: BackupProfileKind,
    profiles: List<AppProfile>,
): Long? {
    val wanted = when (kind) {
        BackupProfileKind.PERSONAL -> listOf(ModelProfileKind.Personal)
        BackupProfileKind.WORK -> listOf(ModelProfileKind.Work, ModelProfileKind.Clone)
    }
    // A real work Profile wins over a clone whatever order the index lists them in.
    return wanted.firstNotNullOfOrNull { wantedKind ->
        profiles.firstOrNull { profile -> profile.kind == wantedKind }?.serial
    }
}
