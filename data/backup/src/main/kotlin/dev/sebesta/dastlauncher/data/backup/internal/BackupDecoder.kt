@file:Suppress("TooManyFunctions")

package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupLayout
import dev.sebesta.dastlauncher.data.backup.BackupRead
import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupRefused
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.ReadRefusal
import java.time.LocalDate

internal fun decodeBackup(bytes: ByteArray): BackupRead {
    val oversized = bytes.size > BackupCodec.MAX_DOCUMENT_BYTES
    val text = if (oversized) null else decodeUtf8(bytes.withoutBom())
    return when {
        oversized -> BackupRefused(ReadRefusal.TOO_LARGE)
        text == null -> BackupRefused(ReadRefusal.UNREADABLE)
        else -> decodeText(text)
    }
}

private fun decodeText(text: String): BackupRead {
    var failure: BackupRead? = null
    val root = try {
        parseJson(text)
    } catch (error: JsonSyntax) {
        failure = refused(error)
        null
    }
    val obj = root as? JsonValue.Obj
    return when {
        failure != null -> failure
        obj == null -> BackupRefused(ReadRefusal.UNREADABLE)
        else -> decodeDocument(obj)
    }
}

private fun decodeDocument(obj: JsonValue.Obj): BackupRead = when (val header = readHeader(obj)) {
    HeaderResult.WrongFormat -> BackupRefused(ReadRefusal.WRONG_FORMAT)
    HeaderResult.Unreadable -> BackupRefused(ReadRefusal.UNREADABLE)
    is HeaderResult.Ok -> documentFrom(obj, header)
}

@Suppress("CyclomaticComplexMethod")
private fun documentFrom(obj: JsonValue.Obj, header: HeaderResult.Ok): BackupReady {
    val settingsRead = readSettings(obj.fields["settings"])
    val webRead = readWeb(obj.fields["webSearch"])
    val settingsInvalid = !settingsRead.valid || !webRead.valid
    val favourites = readSection(obj, "favourites", ::readFavourite)
    val folders = readSection(obj, "folders", ::readFolder)
    val layoutInvalid = !favourites.valid || !folders.valid
    val renames = readSection(obj, "renames", ::readRename)
    val hidden = readSection(obj, "hiddenApps", ::readHidden)
    val popupContent = readSection(obj, "popupContent", ::readPopupContent)
    val icons = readSection(obj, "iconChoices", ::readIcon)
    val widgets = readSection(obj, "widgets", ::readWidget)
    val usage = readUsageSection(obj)
    val listed = readListedSection(obj)
    val modes = readModesSection(obj)
    return BackupReady(
        document = BackupDocument(
            formatVersion = header.version,
            appVersion = header.appVersion,
            writtenOn = header.writtenOn,
            settings = if (settingsInvalid) BackupSettings().resolved() else settingsRead.settings,
            webSearch = if (settingsInvalid) standardWebSearch() else webRead.choice,
            layout = BackupLayout(
                favourites = if (layoutInvalid) emptyList() else favourites.values,
                folders = if (layoutInvalid) emptyList() else folders.values,
                renames = if (renames.valid) renames.values else emptyList(),
                hiddenApps = if (hidden.valid) hidden.values else emptyList(),
                popupContent = if (popupContent.valid) popupContent.values else emptyList(),
                iconChoices = if (icons.valid) icons.values else emptyList(),
                widgets = if (widgets.valid) widgets.values else emptyList(),
                listedShortcuts = if (listed.valid) listed.values else null,
                modes = if (modes.valid) modes.values else null,
            ),
            usageHistory = if (usage.valid) usage.values else null,
        ),
        missingSections = missingSections(obj),
        invalidSections = invalidSections(
            mapOf(
                BackupSection.SETTINGS to settingsInvalid,
                BackupSection.FAVOURITES_AND_FOLDERS to layoutInvalid,
                BackupSection.RENAMES to !renames.valid,
                BackupSection.HIDDEN_APPS to !hidden.valid,
                BackupSection.POPUP_CONTENT to !popupContent.valid,
                BackupSection.ICON_CHOICES to !icons.valid,
                BackupSection.WIDGETS to !widgets.valid,
                BackupSection.USAGE_HISTORY to !usage.valid,
                BackupSection.LISTED_SHORTCUTS to !listed.valid,
                BackupSection.MODES to !modes.valid,
            ),
        ),
    )
}

private fun invalidSections(flags: Map<BackupSection, Boolean>): Set<BackupSection> =
    flags.filterValues { invalid -> invalid }.keys

/**
 * Sections the file does not carry. Usage history is absent by design when it was not exported and an
 * import keeps the current history then, so it never counts as missing here. Listed shortcuts are the
 * same: a file from before the section existed carries none, and importing it keeps the registry, so
 * it must not warn that replacing the section clears what is on this phone.
 */
private fun missingSections(obj: JsonValue.Obj): Set<BackupSection> {
    val missing = linkedSetOf<BackupSection>()
    if ("settings" !in obj.fields && "webSearch" !in obj.fields) missing += BackupSection.SETTINGS
    if ("favourites" !in obj.fields || "folders" !in obj.fields) {
        missing += BackupSection.FAVOURITES_AND_FOLDERS
    }
    if ("renames" !in obj.fields) missing += BackupSection.RENAMES
    if ("hiddenApps" !in obj.fields) missing += BackupSection.HIDDEN_APPS
    if ("popupContent" !in obj.fields) missing += BackupSection.POPUP_CONTENT
    if ("iconChoices" !in obj.fields) missing += BackupSection.ICON_CHOICES
    if ("widgets" !in obj.fields) missing += BackupSection.WIDGETS
    return missing
}

private fun readUsageSection(obj: JsonValue.Obj): UsageSection {
    val parsed = if ("usageHistory" in obj.fields) readSection(obj, "usageHistory", ::readUsage) else null
    return if (parsed == null) {
        UsageSection(valid = true, values = null)
    } else if (parsed.valid) {
        UsageSection(valid = true, values = parsed.values)
    } else {
        UsageSection(valid = false, values = null)
    }
}

/**
 * The listed registry, or null values when the file has no such section. Missing is valid and keeps
 * the registry; present but unreadable is invalid and also keeps it, reported as an invalid section.
 */
private fun readListedSection(obj: JsonValue.Obj): ListedSection {
    val parsed = if ("listedShortcuts" in obj.fields) {
        readSection(obj, "listedShortcuts", ::readListedShortcut)
    } else {
        null
    }
    return when {
        parsed == null -> ListedSection(valid = true, values = null)
        parsed.valid -> ListedSection(valid = true, values = parsed.values)
        else -> ListedSection(valid = false, values = null)
    }
}

/**
 * The modes section, or null values when the file has none. Missing is valid and keeps the modes on
 * the phone; present but unreadable (including more modes than the model allows) is invalid and also
 * keeps them, reported as an invalid section. Unknown sections elsewhere in the file are ignored by
 * this decoder, which is why the format stays version 1.
 */
private fun readModesSection(obj: JsonValue.Obj): ModesSection {
    val parsed = if ("modes" in obj.fields) readSection(obj, "modes", ::readMode) else null
    return when {
        parsed == null -> ModesSection(valid = true, values = null)

        parsed.valid && parsed.values.size <= MAX_BACKUP_MODES ->
            ModesSection(valid = true, values = parsed.values.distinctBy { it.id })

        else -> ModesSection(valid = false, values = null)
    }
}

private data class ModesSection(
    val valid: Boolean,
    val values: List<dev.sebesta.dastlauncher.data.backup.BackupMode>?,
)

private data class ListedSection(
    val valid: Boolean,
    val values: List<dev.sebesta.dastlauncher.data.backup.ListedShortcut>?,
)

private fun readHeader(obj: JsonValue.Obj): HeaderResult {
    val nameField = obj.fields["formatName"]
    return when {
        nameField != null && nameField !is JsonValue.Str -> HeaderResult.Unreadable
        nameField !is JsonValue.Str || nameField.value != BackupCodec.FORMAT_NAME -> HeaderResult.WrongFormat
        else -> readSupportedHeader(obj)
    }
}

private fun readSupportedHeader(obj: JsonValue.Obj): HeaderResult {
    val version = (obj.fields["formatVersion"] as? JsonValue.Num)?.raw?.toIntOrNull()
    val appVersion = (obj.fields["appVersion"] as? JsonValue.Str)?.value?.takeIf { it.isNotBlank() }
    val writtenOn = parseDate((obj.fields["writtenOn"] as? JsonValue.Str)?.value)
    val versionOk = version != null && version >= OLDEST_FORMAT_VERSION
    val textOk = appVersion != null && writtenOn != null
    return if (!versionOk || !textOk) {
        HeaderResult.Unreadable
    } else {
        HeaderResult.Ok(version, appVersion, writtenOn)
    }
}

private sealed interface HeaderResult {
    data class Ok(val version: Int, val appVersion: String, val writtenOn: LocalDate) : HeaderResult

    data object WrongFormat : HeaderResult

    data object Unreadable : HeaderResult
}

private data class UsageSection(val valid: Boolean, val values: List<dev.sebesta.dastlauncher.data.backup.UsageRecord>?)

@Suppress("SwallowedException")
private fun refused(error: JsonSyntax): BackupRead {
    val unused = error.message
    return if (unused == null) BackupRefused(ReadRefusal.UNREADABLE) else BackupRefused(ReadRefusal.UNREADABLE)
}

private const val OLDEST_FORMAT_VERSION: Int = 1
