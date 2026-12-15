package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind as NotificationProfileKind

/** Text a test plants in notifications so it can prove the text never leaks into a printed form. */
internal const val SENTINEL_TITLE = "SENTINEL-title-4711"
internal const val SENTINEL_BODY = "SENTINEL-body-4711"
internal const val SENTINEL_KEY = "SENTINEL-key-4711"
internal const val SENTINEL_LABEL = "SENTINEL-label-4711"

internal const val PERSONAL_SERIAL = 0L
internal const val WORK_SERIAL = 10L
internal const val PRIVATE_SERIAL = 20L

internal fun appEntry(
    packageName: String,
    label: String,
    serial: Long = PERSONAL_SERIAL,
    kind: ProfileKind = ProfileKind.Personal,
    isSelf: Boolean = false,
) = AppEntry(
    id = AppEntryId(packageName, "$packageName.Main", serial),
    label = label,
    profileKind = kind,
    section = label.take(1),
    isSelf = isSelf,
)

internal fun indexOf(vararg entries: AppEntry) = AppIndex(
    status = AppIndexStatus.Ready,
    sections = listOf(AppSection(label = "A", entries = entries.toList())),
    profiles = emptyList(),
    canPauseProfiles = false,
    privateSpace = null,
)

internal fun entry(
    key: String,
    postedAtMillis: Long,
    title: String = "Title $key",
    lockScreenTitle: String? = title,
    lockScreenText: String? = "Text $key",
    clearable: Boolean = true,
) = SheetEntry(
    key = key,
    title = title,
    body = "Body $key",
    postedAtMillis = postedAtMillis,
    clearable = clearable,
    progress = null,
    lockScreenTitle = lockScreenTitle,
    lockScreenText = lockScreenText,
)

internal fun sheet(
    packageName: String,
    primary: List<SheetEntry>,
    silent: List<SheetEntry> = emptyList(),
    serial: Long = PERSONAL_SERIAL,
    kind: NotificationProfileKind = NotificationProfileKind.PERSONAL,
) = AppSheet(
    packageName = packageName,
    profile = ProfileRef(id = serial.toString(), kind = kind),
    primary = primary,
    silent = silent,
)
