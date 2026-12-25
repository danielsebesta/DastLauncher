package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.SkipReason
import dev.sebesta.dastlauncher.data.backup.UsageKind
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement

internal fun keepApp(
    app: AppReference,
    section: BackupSection,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
    packageOnly: Boolean,
): Boolean {
    val reason = when {
        app.profileKind == ProfileKind.WORK && !device.workProfilePresent -> SkipReason.MISSING_WORK_PROFILE
        packageOnly && !index.hasPackage(app.packageName, app.profileKind) -> SkipReason.MISSING_APP
        !packageOnly && !index.hasActivity(app) -> SkipReason.MISSING_APP
        else -> null
    }
    if (reason != null) draft.skip(section, reason, app.packageName)
    return reason == null
}

internal fun keepWidget(widget: WidgetPlacement, device: DeviceSnapshot, draft: ImportDraft): Boolean {
    val profileMissing = widget.profileKind == ProfileKind.WORK && !device.workProfilePresent
    if (profileMissing) draft.skip(BackupSection.WIDGETS, SkipReason.MISSING_WORK_PROFILE, widget.providerPackage)
    return !profileMissing
}

internal fun keptIcon(
    choice: IconChoice,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): IconChoice? {
    val packInstalled = choice.packPackage.isBlank() || choice.packPackage in device.installedIconPacks
    if (!packInstalled) {
        draft.skip(BackupSection.ICON_CHOICES, SkipReason.MISSING_ICON_PACK, choice.packPackage)
        return null
    }
    val appKept = keepApp(choice.app, BackupSection.ICON_CHOICES, device, index, draft, packageOnly = false)
    return if (appKept) choice else null
}

internal fun keepUsage(
    record: UsageRecord,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): Boolean {
    val mention = usageMention(record)
    return if (mention == null) {
        keepUntargeted(record, device, draft)
    } else {
        keepApp(mention, BackupSection.USAGE_HISTORY, device, index, draft, record.kind == UsageKind.SHORTCUT)
    }
}

internal fun appliedPopupContent(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<PopupContentOverride>? {
    if (!sectionOpen(BackupSection.POPUP_CONTENT, selected, invalid)) return null
    return document.layout.popupContent.distinctBy { it.app }.filter { choice ->
        keepApp(choice.app, BackupSection.POPUP_CONTENT, device, index, draft, packageOnly = false)
    }
}

internal fun adjustSettings(
    settings: BackupSettings,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): BackupSettings {
    val resolved = settings.resolved()
    val lists = resolved.lists.toMutableMap()
    lists[SettingKey.ICON_PACK_PACKAGES] = resolved.lists.getValue(SettingKey.ICON_PACK_PACKAGES).filter { pack ->
        val installed = pack in device.installedIconPacks
        if (!installed) draft.skip(BackupSection.SETTINGS, SkipReason.MISSING_ICON_PACK, pack)
        installed
    }
    resolved.lists[SettingKey.USAGE_BREAKER_APPS]?.let { entries ->
        lists[SettingKey.USAGE_BREAKER_APPS] = keptAppEntries(entries, device, index, draft)
    }
    val texts = resolved.texts.toMutableMap()
    val choices = resolved.choices.toMutableMap()
    clearTarget(texts, SettingKey.CLOCK_TAP_PACKAGE, SettingKey.CLOCK_TAP_ACTIVITY, device, index, draft)
    clearTarget(texts, SettingKey.DATE_TAP_PACKAGE, SettingKey.DATE_TAP_ACTIVITY, device, index, draft)
    clearPackage(texts, SettingKey.GLANCE_WEATHER_PACKAGE, device, index, draft)
    clearGestureTargets(choices, texts, device, index, draft)
    return resolved.copy(lists = lists, texts = texts, choices = choices)
}

private fun clearGestureTargets(
    choices: MutableMap<String, String>,
    texts: MutableMap<String, String>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
) {
    for (wireKey in GESTURE_WIRE_KEYS) {
        if (choices[wireKey] != SettingKey.OPEN_APP) continue
        val (packageKey, activityKey, profileKey) = gesturePayloadKeys(wireKey)
        val packageName = texts[packageKey].orEmpty()
        val profile = when (texts[profileKey]) {
            ProfileKind.WORK.wire -> ProfileKind.WORK
            else -> ProfileKind.PERSONAL
        }
        val installed = packageName.isNotBlank() &&
            (profile != ProfileKind.WORK || device.workProfilePresent) &&
            index.hasActivity(AppReference(packageName, texts[activityKey].orEmpty(), profile))
        if (!installed) {
            choices[wireKey] = SettingKey.NOTHING
            texts[packageKey] = ""
            texts[activityKey] = ""
            texts[profileKey] = ""
            if (packageName.isNotBlank()) {
                draft.skip(BackupSection.SETTINGS, SkipReason.MISSING_APP, packageName)
            }
        }
    }
}

private fun keepUntargeted(record: UsageRecord, device: DeviceSnapshot, draft: ImportDraft): Boolean {
    val blocked = record.profileKind == ProfileKind.WORK && !device.workProfilePresent
    if (blocked) draft.skip(BackupSection.USAGE_HISTORY, SkipReason.MISSING_WORK_PROFILE, record.key)
    return !blocked
}

internal fun usageMention(record: UsageRecord): AppReference? {
    val applicable = record.kind == UsageKind.APP || record.kind == UsageKind.SHORTCUT
    val parts = if (applicable) record.key.split('/', limit = 2) else emptyList()
    val packageName = parts.firstOrNull()?.takeIf { it.isNotBlank() }
    val qualifier = parts.getOrNull(1).orEmpty()
    return if (packageName == null) null else AppReference(packageName, qualifier, record.profileKind)
}

private fun clearTarget(
    texts: MutableMap<String, String>,
    packageKey: String,
    activityKey: String,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
) {
    val packageName = texts[packageKey].orEmpty()
    if (packageName.isNotBlank() && !targetInstalled(packageName, texts[activityKey].orEmpty(), device, index)) {
        texts[packageKey] = ""
        texts[activityKey] = ""
        draft.skip(BackupSection.SETTINGS, SkipReason.MISSING_APP, packageName)
    }
}

private fun clearPackage(
    texts: MutableMap<String, String>,
    packageKey: String,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
) {
    val packageName = texts[packageKey].orEmpty()
    if (packageName.isNotBlank() && !targetInstalled(packageName, "", device, index)) {
        texts[packageKey] = ""
        draft.skip(BackupSection.SETTINGS, SkipReason.MISSING_APP, packageName)
    }
}

private fun targetInstalled(
    packageName: String,
    activityName: String,
    device: DeviceSnapshot,
    index: InstalledIndex,
): Boolean {
    val profiles = mutableListOf(ProfileKind.PERSONAL)
    if (device.workProfilePresent) profiles += ProfileKind.WORK
    return profiles.any { profile ->
        if (activityName.isBlank()) {
            index.hasPackage(packageName, profile)
        } else {
            index.hasActivity(AppReference(packageName, activityName, profile))
        }
    }
}
