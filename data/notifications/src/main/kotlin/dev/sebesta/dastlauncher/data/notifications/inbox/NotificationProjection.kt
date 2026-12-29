package dev.sebesta.dastlauncher.data.notifications.inbox

import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind

const val MAX_VISIBLE_BADGE_COUNT = 99

internal fun projectNotifications(view: NotificationView): InboxSnapshot {
    val visible = view.records.excludingCoveredSummaries().map { record ->
        val options = record.notification.options
        if (options == null) {
            record
        } else {
            record.copy(
                notification = record.notification.copy(options = view.settings.policy.apply(options)),
            )
        }
    }
    val privateSpace = visible.filter { it.notification.app.profile.kind == ProfileKind.PRIVATE }
    val home = visible.filter { it.notification.app.profile.kind != ProfileKind.PRIVATE }
    val onHome = home.filterNot { it.notification.options?.effective == NoticeRule.Hide }
    return InboxSnapshot(
        homePreviews = homePreviews(onHome, view.settings, view.interruptionFilter),
        badges = badges(onHome, view.settings, view.interruptionFilter),
        sheets = sheets(home),
        progress = progress(onHome),
        privateSpaceBadges = badges(privateSpace, view.settings, view.interruptionFilter),
        privateSpaceSheets = sheets(privateSpace),
        privateSpaceProgress = progress(privateSpace),
    )
}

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

private val callsFirst = compareByDescending<SequencedNotification> { it.notification.isCall() }

private fun IncomingNotification.isCall(): Boolean = actions.any { it.kind.isCall() }

private fun homePreviews(
    records: List<SequencedNotification>,
    settings: NotificationSettings,
    filter: InterruptionFilter,
): List<HomePreview> = records
    .filter { it.notification.showsOnHome(settings, filter) }
    .groupBy { it.notification.app.packageName to it.notification.app.profile.id }
    .mapNotNull { (_, group) ->
        val newest = group.maxWith(byRecency)
        homePreviewText(newest.notification).takeUnless { it.isBlank }?.let(newest::toHomePreview)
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
        val ordered = group.sortedWith(callsFirst.then(byRecency.reversed()))
        val sample = ordered.first().notification
        val (silent, primary) = ordered.partition { it.notification.isSilent() && !it.notification.isCall() }
        AppSheet(
            packageName = sample.app.packageName,
            profile = sample.app.profile,
            primary = primary.map { it.notification.toSheetEntry() },
            silent = silent.map { it.notification.toSheetEntry() },
        )
    }
    .filter { it.primary.isNotEmpty() || it.silent.isNotEmpty() }
    .sortedWith(compareBy({ it.packageName }, { it.profile.id }))

private fun progress(records: List<SequencedNotification>): List<AppProgress> = records
    .filter { it.notification.content.progress?.isPresent() == true }
    .groupBy { it.notification.app.packageName to it.notification.app.profile.id }
    .map { (_, group) -> group.maxWith(byRecency).toProgress() }
    .sortedWith(compareBy({ it.packageName }, { it.profile.id }))

private fun SequencedNotification.toHomePreview(preview: PreviewText): HomePreview = HomePreview(
    key = notification.key,
    packageName = notification.app.packageName,
    profile = notification.app.profile,
    text = preview.text,
    postedAtMillis = notification.postedAtMillis,
    clearable = notification.flags.clearable,
    title = preview.title,
    own = preview.own,
    avatar = notification.avatar(),
    attachment = preview.attachment,
    sender = preview.sender,
)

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
