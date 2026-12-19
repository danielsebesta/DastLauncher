package dev.sebesta.dastlauncher.core.model

import java.text.Normalizer
import java.util.Locale

enum class NotificationDelivery {
    Show,

    SummaryOnly,

    Snoozed,

    Suppressed,
}

enum class NotificationDecisionReason {
    NoRuleMatched,

    RuleMatched,

    RuleSnoozed,
}

class NotificationTimeWindow(
    startMinute: Int,
    endMinute: Int,
) {
    val startMinute: Int = startMinute.mod(MINUTES_PER_DAY)
    val endMinute: Int = endMinute.mod(MINUTES_PER_DAY)

    val isAllDay: Boolean
        get() = startMinute == endMinute

    fun contains(minuteOfDay: Int): Boolean {
        val minute = minuteOfDay.mod(MINUTES_PER_DAY)
        return when {
            isAllDay -> true
            startMinute < endMinute -> minute in startMinute until endMinute
            else -> minute >= startMinute || minute < endMinute
        }
    }

    override fun equals(other: Any?): Boolean =
        other is NotificationTimeWindow &&
            startMinute == other.startMinute &&
            endMinute == other.endMinute

    override fun hashCode(): Int = 31 * startMinute + endMinute

    override fun toString(): String =
        "NotificationTimeWindow(startMinute=$startMinute, endMinute=$endMinute)"

    companion object {
        const val MINUTES_PER_DAY: Int = 24 * 60

        fun of(
            startHour: Int,
            startMinute: Int,
            endHour: Int,
            endMinute: Int,
        ): NotificationTimeWindow = NotificationTimeWindow(
            startMinute = startHour * 60 + startMinute,
            endMinute = endHour * 60 + endMinute,
        )
    }
}

class NotificationRule(
    val id: String,
    packageNames: Collection<String>,
    keywords: Collection<String>,
    val delivery: NotificationDelivery,
    val window: NotificationTimeWindow? = null,
    val snoozeUntilEpochMs: Long? = null,
    val profile: ProfileKind = ProfileKind.Personal,
    val enabled: Boolean = true,
) {
    val packageNames: Set<String> = packageNames
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .take(NotificationRules.MAX_PACKAGES_PER_RULE)
        .toSet()

    val keywords: List<String> = keywords
        .map { it.trim().take(NotificationRules.MAX_KEYWORD_CHARS) }
        .filter { it.isNotEmpty() }
        .distinct()
        .take(NotificationRules.MAX_KEYWORDS_PER_RULE)

    internal val foldedKeywords: List<String> =
        this.keywords.map { NotificationRules.fold(it) }.filter { it.isNotEmpty() }

    val isBackupEligible: Boolean
        get() = profile != ProfileKind.Private

    override fun toString(): String =
        "NotificationRule(id=$id, profile=$profile, enabled=$enabled, " +
            "delivery=$delivery, packages=${packageNames.size}, " +
            "keywords=${keywords.size}, window=$window, " +
            "snoozed=${snoozeUntilEpochMs != null})"
}

class NotificationMetadata(
    val packageName: String,
    val profile: ProfileKind,
    val title: String?,
    val text: String?,
    val postedAtEpochMs: Long,
    val minuteOfDay: Int,
) {
    override fun toString(): String =
        "NotificationMetadata(profile=$profile, hasTitle=${!title.isNullOrEmpty()}, " +
            "hasText=${!text.isNullOrEmpty()})"
}

data class NotificationDecision(
    val delivery: NotificationDelivery,
    val reason: NotificationDecisionReason,
    val matchedRuleId: String?,
    val snoozeUntilEpochMs: Long? = null,
)

object NotificationRules {
    const val MAX_RULES: Int = 200
    const val MAX_PACKAGES_PER_RULE: Int = 100
    const val MAX_KEYWORDS_PER_RULE: Int = 20
    const val MAX_KEYWORD_CHARS: Int = 64
    const val MAX_CONTENT_CHARS: Int = 2_000

    fun evaluate(
        rules: List<NotificationRule>,
        notification: NotificationMetadata,
        nowEpochMs: Long,
    ): NotificationDecision {
        val content = lazy { foldContent(notification) }
        val rule = rules.take(MAX_RULES).firstOrNull { candidate ->
            scopeMatches(candidate, notification, content) &&
                (isSnoozedAt(candidate, nowEpochMs) || candidate.window.allows(notification.minuteOfDay))
        } ?: return NotificationDecision(
            delivery = NotificationDelivery.Show,
            reason = NotificationDecisionReason.NoRuleMatched,
            matchedRuleId = null,
        )
        val matchedRuleId = rule.id.takeUnless { rule.profile == ProfileKind.Private }
        if (isSnoozedAt(rule, nowEpochMs)) {
            return NotificationDecision(
                delivery = NotificationDelivery.Snoozed,
                reason = NotificationDecisionReason.RuleSnoozed,
                matchedRuleId = matchedRuleId,
                snoozeUntilEpochMs = rule.snoozeUntilEpochMs,
            )
        }
        return NotificationDecision(
            delivery = rule.delivery,
            reason = NotificationDecisionReason.RuleMatched,
            matchedRuleId = matchedRuleId,
            snoozeUntilEpochMs = rule.snoozeUntilEpochMs.takeIf { rule.delivery == NotificationDelivery.Snoozed },
        )
    }

    private fun NotificationTimeWindow?.allows(minuteOfDay: Int): Boolean = this == null || contains(minuteOfDay)

    private fun isSnoozedAt(rule: NotificationRule, nowEpochMs: Long): Boolean =
        rule.snoozeUntilEpochMs?.let { nowEpochMs < it } ?: false

    private fun scopeMatches(
        rule: NotificationRule,
        notification: NotificationMetadata,
        content: Lazy<String>,
    ): Boolean =
        rule.enabled &&
            profileMatches(rule.profile, notification.profile) &&
            (rule.packageNames.isEmpty() || notification.packageName in rule.packageNames) &&
            (rule.foldedKeywords.isEmpty() || rule.foldedKeywords.any { it in content.value })

    fun backupEligibleRules(rules: List<NotificationRule>): List<NotificationRule> =
        rules.take(MAX_RULES).filter { it.isBackupEligible }

    private fun profileMatches(
        ruleProfile: ProfileKind,
        notificationProfile: ProfileKind,
    ): Boolean = ruleProfile == notificationProfile

    private fun foldContent(notification: NotificationMetadata): String {
        val title = notification.title?.take(MAX_CONTENT_CHARS).orEmpty()
        val text = notification.text?.take(MAX_CONTENT_CHARS).orEmpty()
        return fold(title) + "\n" + fold(text)
    }

    internal fun fold(value: String): String {
        val decomposed = Normalizer.normalize(value, Normalizer.Form.NFD)
        val stripped = StringBuilder(decomposed.length)
        for (char in decomposed) {
            if (Character.getType(char) != Character.NON_SPACING_MARK.toInt()) {
                stripped.append(char)
            }
        }
        return stripped.toString().lowercase(Locale.ROOT)
    }
}
