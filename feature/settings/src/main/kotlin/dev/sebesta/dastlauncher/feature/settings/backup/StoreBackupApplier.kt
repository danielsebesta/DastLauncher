package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppProfile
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
import dev.sebesta.dastlauncher.data.library.HiddenLevel
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.media.MusicAppPackageWriter
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.preferences.SearchPreferences
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.AppVersionSource
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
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
) : BackupApplier {
    @Suppress("TooGenericExceptionCaught")
    override suspend fun apply(plan: ImportPlan) {
        val before = capture()
        undoCopy.save(undoBytes(before))
        val attempted = mutableSetOf<BackupSection>()
        try {
            applySectionsOf(plan, attempted)
        } catch (cancelled: CancellationException) {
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
            applyFavouritesAndFolders(plan.applied.favourites.orEmpty(), plan.applied.folders.orEmpty())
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
    private suspend fun applyFavouritesAndFolders(favourites: List<Favourite>, folders: List<BackupFolder>) {
        for (folder in library.folders.first()) {
            requireWritten(library.deleteFolder(folder.id))
        }
        for (target in currentFavouriteTargets()) {
            requireWritten(library.removeFavourite(target))
        }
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
            requireWritten(library.rename(label.target, ""))
        }
        for (rename in renames) {
            requireWritten(library.rename(LibraryTarget.App(rename.app.toLibraryKey()), rename.label))
        }
    }

    /** Replaces the hidden apps: show every currently hidden app, then hide the planned ones. */
    private suspend fun applyHidden(hiddenApps: List<BackupHiddenApp>) {
        for (hidden in library.hiddenApps.first()) {
            requireWritten(library.setHiddenLevel(hidden.key, HiddenLevel.Shown))
        }
        for (hidden in hiddenApps) {
            requireWritten(library.setHiddenLevel(hidden.app.toLibraryKey(), hidden.level.toLibraryLevel()))
        }
    }

    /** Replaces the popup content overrides: clear every current one, then set the planned ones. */
    private suspend fun applyPopupContent(overrides: List<BackupPopupContentOverride>) {
        for (current in library.popupContent.first()) {
            requireWritten(library.setPopupContent(current.key, emptySet()))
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
            widgetPlacements.delete(placement.uuid)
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

    private suspend fun currentFavouriteTargets(): List<LibraryTarget> =
        library.favourites.first().mapNotNull { item ->
            when (item) {
                is dev.sebesta.dastlauncher.data.library.FavouriteItem.App -> LibraryTarget.App(item.key)
                is dev.sebesta.dastlauncher.data.library.FavouriteItem.Shortcut -> LibraryTarget.Shortcut(item.key)
                is dev.sebesta.dastlauncher.data.library.FavouriteItem.Folder -> null
            }
        }

    private suspend fun capture(): Snapshot = Snapshot(
        stored = reader.stored(),
        settings = reader.backupSettings(),
        webSearch = reader.webSearch(),
        layout = reader.layout(),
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
        for (section in attempted) {
            try {
                applySection(section, restore)
            } catch (rollbackFailure: Exception) {
                failure.addSuppressed(rollbackFailure)
            }
        }
    }

    private suspend fun applySection(section: BackupSection, plan: ImportPlan) {
        when (section) {
            BackupSection.SETTINGS -> applySettings(plan)

            BackupSection.FAVOURITES_AND_FOLDERS ->
                applyFavouritesAndFolders(plan.applied.favourites.orEmpty(), plan.applied.folders.orEmpty())

            BackupSection.RENAMES -> applyRenames(plan.applied.renames.orEmpty())

            BackupSection.HIDDEN_APPS -> applyHidden(plan.applied.hiddenApps.orEmpty())

            BackupSection.POPUP_CONTENT -> applyPopupContent(plan.applied.popupContent.orEmpty())

            BackupSection.WIDGETS -> applyWidgets(plan.extras.widgets.orEmpty())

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

private data class WidgetRestoreGroup(
    val sortKey: Int,
    val firstIndex: Int,
    val stackId: String?,
    val members: List<IndexedValue<BackupWidgetPlacement>>,
)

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

private fun BackupProfileKind.toWidgetProfileKind(): WidgetProfileKind = when (this) {
    BackupProfileKind.PERSONAL -> WidgetProfileKind.Personal
    BackupProfileKind.WORK -> WidgetProfileKind.Work
}

/** The popup owner a restored placement keeps; only an app-sheet widget can sit inside a popup. */
private fun BackupWidgetPlacement.restoredHostAppKey(): String? =
    layout.hostAppKey?.takeIf { layout.surface == BackupWidgetSurface.APP_SHEET && it.isNotBlank() }

private fun BackupWidgetPlacement.restoredStackId(): String? {
    if (layout.surface == BackupWidgetSurface.APP_SHEET || layout.fillsScreen || layout.replacesClock) return null
    return layout.stackId?.takeIf { it.isNotBlank() }
}

/** The placeholder a restored placement starts as: committed, unstacked, at [sortOrder] on its surface. */
private fun BackupWidgetPlacement.toPlaceholder(
    sortOrder: Int,
    profileSerial: Long?,
): WidgetPlacement = WidgetPlacement(
    uuid = UUID.randomUUID().toString(),
    appWidgetId = null,
    provider = WidgetProviderIdentity(providerPackage, providerClass),
    profileKind = profileKind.toWidgetProfileKind(),
    profileSerial = profileSerial,
    surface = layout.surface.toWidgetSurface(),
    heightDp = layout.heightDp,
    savedLabel = layout.savedLabel,
    isPendingConfig = false,
    fullWidth = layout.fullWidth,
    sortOrder = sortOrder,
    fillsScreen = layout.fillsScreen,
    replacesClock = layout.replacesClock,
    stackId = null,
    stackOrder = 0,
    hostAppKey = restoredHostAppKey(),
)

private fun BackupWidgetSurface.toWidgetSurface(): WidgetSurface = when (this) {
    BackupWidgetSurface.HOME_INLINE -> WidgetSurface.HomeInline
    BackupWidgetSurface.WIDGET_PAGE -> WidgetSurface.WidgetPage
    BackupWidgetSurface.APP_SHEET -> WidgetSurface.AppSheet
}

private fun profileSerialOf(
    kind: BackupProfileKind,
    profiles: List<AppProfile>,
): Long? {
    val wanted = when (kind) {
        BackupProfileKind.PERSONAL -> listOf(ModelProfileKind.Personal)
        BackupProfileKind.WORK -> listOf(ModelProfileKind.Work, ModelProfileKind.Clone)
    }
    return profiles.firstOrNull { profile -> profile.kind in wanted }?.serial
}
