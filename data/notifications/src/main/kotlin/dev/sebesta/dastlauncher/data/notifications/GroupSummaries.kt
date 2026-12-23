package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification

internal class GroupSummaries {
    private var children: Map<String, Set<String>> = emptyMap()
    private var summaries: Map<String, String> = emptyMap()

    fun read(notifications: List<IncomingNotification>) {
        val grouped = notifications.filter { it.flags.group != null }
        children = grouped.filter { it.flags.group?.summary == false }
            .groupBy({ it.groupIdentity() }, { it.key })
            .mapValues { (_, keys) -> keys.toSet() }
        summaries = grouped.filter { it.flags.group?.summary == true && it.flags.clearable }
            .associate { it.groupIdentity() to it.key }
    }

    fun leftWithoutChildren(removed: Set<String>): List<String> {
        val emptied = children.filterValues { keys -> keys.any { it in removed } && keys.all { it in removed } }.keys
        children = children.mapValues { (_, keys) -> keys - removed }
        return emptied.mapNotNull { summaries[it] }.also { summaries = summaries - emptied }
    }

    fun clear() = read(emptyList())
}

internal fun IncomingNotification.groupIdentity(): String =
    "${app.packageName}|${app.profile.id}|${flags.group?.key}"
