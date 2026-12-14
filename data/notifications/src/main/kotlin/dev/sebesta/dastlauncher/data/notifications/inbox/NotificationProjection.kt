package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.SheetAction
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.data.notifications.model.SheetReply

/** Badge counts stop here so the marker can read 99+. */
internal const val MAX_VISIBLE_BADGE_COUNT = 99

internal fun projectNotifications(view: NotificationView): InboxSnapshot {
    val visible = view.records.excludingCoveredSummaries()
    val privateSpace = visible.filter { it.notification.app.profile.kind == ProfileKind.PRIVATE }
    val home = visible.filter { it.notification.app.profile.kind != ProfileKind.PRIVATE }
    return InboxSnapshot(
        homePreviews = homePreviews(home, view.settings, view.interruptionFilter),
        badges = badges(home, view.settings, view.interruptionFilter),
        sheets = sheets(home),
        progress = progress(home),
        privateSpaceBadges = badges(privateSpace, view.settings, view.interruptionFilter),
        privateSpaceSheets = sheets(privateSpace),
        privateSpaceProgress = progress(privateSpace),
    )
}

/**
 * Summaries stay stored so a lone summary can return after its children are removed.
 * They are left out of the snapshot while any child in the same group is active.
 */
internal fun List<SequencedNotification>.excludingCoveredSummaries(): List<SequencedNotification> {
    val covered = mapNotNull { record ->
        val group = record.notification.flags.group
        if (group == null || group.summary) null else record.groupIdentity()
    }.toSet()
    return filter { record ->
        val group = record.notification.flags.group
        val identity = record.groupIdentity()
        val coveredSummary = group?.summary == true && identity != null && identity in covered
        !coveredSummary
    }
}

private val byRecency = compareBy<SequencedNotification> { it.notification.postedAtMillis }
    .thenBy { it.sequence }

private fun homePreviews(
    records: List<SequencedNotification>,
    settings: NotificationSettings,
    filter: InterruptionFilter,
): List<HomePreview> = records
    .filter { it.notification.showsOnHome(settings, filter) }
    .groupBy { it.notification.app.packageName to it.notification.app.profile.id }
    .mapNotNull { (_, group) ->
        val newest = group.maxWith(byRecency)
        val text = homePreviewText(newest.notification)
        if (text.isBlank()) null else newest.toHomePreview(text)
    }
    .sortedWith(compareBy({ it.packageName }, { it.profile.id }))

private fun badges(
    records: List<SequencedNotification>,
    settings: NotificationSettings,
    filter: InterruptionFilter,
): List<BadgeCount> = records
    .filter { it.notification.countsForBadge(settings, filter) }
    .groupBy { it.notification.app.packageName to it.notification.app.profile.id }
    .map { (_, group) ->
        val sample = group.first().notification
        val total = group.size
        BadgeCount(
            packageName = sample.app.packageName,
            profile = sample.app.profile,
            count = total.coerceAtMost(MAX_VISIBLE_BADGE_COUNT),
            exceedsCap = total > MAX_VISIBLE_BADGE_COUNT,
        )
    }
    .sortedWith(compareBy({ it.packageName }, { it.profile.id }))

private fun sheets(records: List<SequencedNotification>): List<AppSheet> = records
    .groupBy { it.notification.app.packageName to it.notification.app.profile.id }
    .map { (_, group) ->
        val ordered = group.sortedWith(byRecency.reversed())
        val sample = ordered.first().notification
        AppSheet(
            packageName = sample.app.packageName,
            profile = sample.app.profile,
            primary = ordered.filter { !it.notification.isSilent() }.map { it.toSheetEntry() },
            silent = ordered.filter { it.notification.isSilent() }.map { it.toSheetEntry() },
        )
    }
    .filter { it.primary.isNotEmpty() || it.silent.isNotEmpty() }
    .sortedWith(compareBy({ it.packageName }, { it.profile.id }))

private fun progress(records: List<SequencedNotification>): List<AppProgress> = records
    .filter { it.notification.content.progress?.isPresent() == true }
    .groupBy { it.notification.app.packageName to it.notification.app.profile.id }
    .map { (_, group) -> group.maxWith(byRecency).toProgress() }
    .sortedWith(compareBy({ it.packageName }, { it.profile.id }))

private fun SequencedNotification.toHomePreview(text: String): HomePreview = HomePreview(
    key = notification.key,
    packageName = notification.app.packageName,
    profile = notification.app.profile,
    text = text,
    postedAtMillis = notification.postedAtMillis,
    clearable = notification.flags.clearable,
)

private fun SequencedNotification.toSheetEntry(): SheetEntry = SheetEntry(
    key = notification.key,
    title = notification.content.title.trim(),
    body = sheetBody(notification),
    postedAtMillis = notification.postedAtMillis,
    clearable = notification.flags.clearable,
    progress = notification.content.progress?.takeIf { it.isPresent() },
    actions = notification.actions.map { SheetAction(id = it.id, label = it.label) },
    reply = notification.replyAction?.let {
        SheetReply(
            id = it.id,
            label = it.remoteInput.label?.toString().orEmpty(),
            choices = it.remoteInput.choices?.map(CharSequence::toString).orEmpty(),
        )
    },
    lockScreenTitle = notification.lockScreenTitle(),
)

/**
 * What a lock screen would show as the title: nothing for a secret notification, the public version's title for a
 * private one, and the title itself for a public one.
 */
internal fun IncomingNotification.lockScreenTitle(): String? = when {
    flags.secret -> null
    flags.privateVisibility -> content.publicTitle.trim()
    else -> content.title.trim()
}?.takeIf { it.isNotEmpty() }

private fun SequencedNotification.toProgress(): AppProgress {
    val report = notification.content.progress
    return AppProgress(
        packageName = notification.app.packageName,
        profile = notification.app.profile,
        notificationKey = notification.key,
        fraction = report?.determinateFraction(),
        indeterminate = report?.indeterminate == true,
        progressStyle = report?.progressStyle == true,
    )
}

private fun SequencedNotification.groupIdentity(): GroupIdentity? {
    val key = notification.flags.group?.key ?: return null
    return GroupIdentity(
        packageName = notification.app.packageName,
        profileId = notification.app.profile.id,
        groupKey = key,
    )
}

private data class GroupIdentity(
    val packageName: String,
    val profileId: String,
    val groupKey: String,
)
