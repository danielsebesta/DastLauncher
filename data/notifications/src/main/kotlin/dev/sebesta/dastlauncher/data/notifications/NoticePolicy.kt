package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.NoticeChannelRule
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import java.security.MessageDigest
import java.util.Base64

internal class NoticePolicy(stored: Set<String> = emptySet(), private val enabled: Boolean = false) {
    companion object {
        val Default = NoticePolicy()
    }

    private val rules = stored.mapNotNull { item ->
        val rule = NoticeRule.entries.firstOrNull { it.name == item.substringAfterLast(':') }
        rule?.let { item.substringBeforeLast(':') to it }
    }.toMap()
    private val customized = rules.keys.filter { ':' in it }.sorted().groupBy { it.substringBefore(':') }

    fun forSettings(target: NoticeOptions, names: Map<String, String>): NoticeOptions {
        val channels = customized[target.packageName].orEmpty().map { key ->
            NoticeChannelRule(key, names[key], rules.getValue(key))
        }
        return apply(target).copy(channels = channels)
    }

    fun channelNames(previous: Map<String, String>, visible: Sequence<NoticeOptions>): Map<String, String> {
        if (customized.isEmpty()) return emptyMap()
        val names = previous.filterKeys { it in rules }.toMutableMap()
        visible.forEach { target ->
            val label = target.channelName?.takeUnless { it.isBlank() }
            if (label != null && target.packageName in customized) {
                val key = target.channelKey()
                if (key != null && key in rules) names[key] = label
            }
        }
        return names
    }

    fun apply(target: NoticeOptions): NoticeOptions {
        val pkg = target.packageName
        val channel = if (pkg in customized) target.channelKey() else null
        return target.copy(
            appRule = rules[pkg] ?: NoticeRule.Default,
            channelRule = channel?.let(rules::get) ?: NoticeRule.Default,
            hasChannelRules = pkg in customized,
            collectionEnabled = enabled,
        )
    }

    fun changed(change: NoticeRuleChange): Set<String> {
        val pkg = change.target.packageName
        val next = rules.toMutableMap()
        val reset = change.resetChannel
        if (reset != null) {
            if (reset.key.startsWith("$pkg:")) next.remove(reset.key, reset.rule)
        } else {
            val key = if (change.wholeApp) pkg else requireNotNull(change.target.channelKey())
            if (change.wholeApp && change.resetChannels) next.keys.removeAll { it.startsWith("$pkg:") }
            if (change.rule == NoticeRule.Default) next.remove(key) else next[key] = change.rule
        }
        return next.mapTo(mutableSetOf()) { (target, rule) -> "$target:${rule.name}" }
    }

    private fun NoticeOptions.channelKey(): String? = channelId?.let {
        val hash = MessageDigest.getInstance("SHA-256").digest("$packageName:$it".toByteArray())
        "$packageName:" + Base64.getEncoder().encodeToString(hash)
    }
}
