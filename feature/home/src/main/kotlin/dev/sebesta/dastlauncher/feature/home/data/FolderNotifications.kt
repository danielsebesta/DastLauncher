package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember

private const val COUNT_CAP = 99

@Immutable
internal data class FolderNotifications(
    val count: Int,
    val exceedsCap: Boolean,
    val appLabel: String,
    val preview: RowNotificationPreview?,
) {
    override fun toString(): String =
        "FolderNotifications(count=$count, exceedsCap=$exceedsCap, preview=${preview != null})"
}

internal fun RowNotifications.ofFolder(members: List<HomeFolderMember>): FolderNotifications? {
    val apps = members.filterIsInstance<HomeFolderMember.App>().map { it.entry }
        .filter { it.profileKind != ProfileKind.Private }
        .mapNotNull { entry -> of(entry.id)?.let { entry.label to it } }
        .distinctBy { (_, notifications) -> notifications.key }
    if (apps.isEmpty()) return null
    val newest = apps.filter { (_, app) -> app.preview != null }
        .maxByOrNull { (_, app) -> app.preview?.postedAtMillis ?: 0 }
    val count = apps.sumOf { (_, app) -> app.count }
    return FolderNotifications(
        count = count.coerceAtMost(COUNT_CAP),
        exceedsCap = count > COUNT_CAP || apps.any { (_, app) -> app.exceedsCap },
        appLabel = newest?.first.orEmpty(),
        preview = newest?.second?.preview,
    )
}
