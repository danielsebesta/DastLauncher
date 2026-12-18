package dev.sebesta.dastlauncher.core.model

import java.text.Normalizer
import java.util.Locale

/*
 * Notification rules (eight-proposals batch c): quiet-delivery decisions from
 * user rules over app package, keyword, time of day and a snooze deadline.
 *
 * Privacy contract, enforced by construction rather than by the UI:
 * - Notification title/text exist only as in-memory matching input
 *   ([NotificationMetadata]). They are never copied into the result:
 *   [NotificationDecision] carries a delivery, a reason enum and at most a
 *   rule id, so there is nothing content-bearing to log, back up or export.
 * - Nothing here is serialisable and no type here may be written to a log.
 *   Every `toString` is redacted: keywords are never printed for any
 *   profile, package names are never printed at all (counts only), so a
 *   Private Space package cannot reach a log line, an exception message or
 *   a test-failure message through this model (app index spec rule 65).
 * - Rules for [ProfileKind.Private] are excluded from backup/export by
 *   [NotificationRules.backupEligibleRules]: a private package name must
 *   not leave the private state, so such rules live only on-device in
 *   whatever private storage the Android layer gives them, or not at all.
 * - Matching is local and offline. No INTERNET, no analytics, ever.
 *
 * The Android layer (not in this patch) maps a notification-listener event
 * into [NotificationMetadata] in memory, asks for a decision, and applies
 * it to DastLauncher's own surfaces (badge, summary, silence). It must not
 * persist the metadata; see DESIGN.md.
 */

/** What DastLauncher does with a notification on its own surfaces. */
enum class NotificationDelivery {
    /** Show normally. The default when no rule matches. */
    Show,

    /** Count it in a quiet summary only: no badge, no sound, no heads-up. */
    SummaryOnly,

    /** Hold it back until the rule's snooze deadline passes. */
    Snoozed,

    /** Do not show or count it at all. */
    Suppressed,
}

/** Why a decision came out as it did. Carries no content and no package. */
enum class NotificationDecisionReason {
    /** No enabled rule matched; delivery is [NotificationDelivery.Show]. */
    NoRuleMatched,

    /** The first matching rule decided the delivery. */
    RuleMatched,

    /** A matching rule is inside its snooze window. */
    RuleSnoozed,
}

/**
 * A local time-of-day window in minutes since midnight, start inclusive,
 * end exclusive. [startMinute] greater than [endMinute] wraps overnight
 * (22:00-07:00 matches 23:30 and 06:30, not 12:00). Equal start and end
 * means the whole day, which is how "all day" is expressed; there is no
 * empty window. Values are wrapped into 0..1439, so untrusted restored
 * values cannot throw.
 */
class NotificationTimeWindow(
    startMinute: Int,
    endMinute: Int,
) {
    val startMinute: Int = startMinute.mod(MINUTES_PER_DAY)
    val endMinute: Int = endMinute.mod(MINUTES_PER_DAY)

    val isAllDay: Boolean
        get() = startMinute == endMinute

    /** Whether [minuteOfDay] (wrapped into 0..1439) falls in the window. */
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

/**
 * One user rule. Rules are evaluated in list order and the first match
 * wins, so list order is the priority the user arranged.
 *
 * A rule matches when all of these hold: it is [enabled], the package
 * filter passes (empty [packageNames] means any app; otherwise an exact,
 * case-sensitive package match, because package names are case-sensitive),
 * and the keyword filter passes (empty [keywords] means any content;
 * otherwise at least one keyword must appear in the title or text).
 *
 * Keyword matching is a substring test after folding both sides: lower
 * case with [Locale.ROOT] and diacritics stripped (NFD, combining marks
 * removed), so "zprava", "ZPRÁVA" and "Zpráva" all match each other. It is
 * deliberately not word-boundary or fuzzy matching; a keyword matches
 * inside a longer word. Only the first
 * [NotificationRules.MAX_CONTENT_CHARS] characters of title and of text
 * are searched, bounding the work on hostile or huge notifications.
 *
 * [window] restricts when the rule's [delivery] applies; outside the
 * window the rule does not match and evaluation continues to later rules.
 * [snoozeUntilEpochMs] is checked before the window: while it is in the
 * future, a package/keyword match yields [NotificationDelivery.Snoozed]
 * even outside the window, because snoozing is the user's explicit
 * "not now" for this rule.
 *
 * [profile] says which profile the rule's packages belong to. A
 * [ProfileKind.Private] rule only matches private notifications, and is
 * never backup/export eligible. A non-private rule never matches a
 * private notification, so a personal rule cannot accidentally act on (or
 * reveal anything about) Private Space traffic; private notifications
 * fall through to [NotificationDelivery.Show] unless a private rule
 * matches them.
 *
 * Inputs are sanitised on construction: blanks dropped, duplicates
 * removed, counts and keyword length capped. [toString] prints counts
 * only: never a package name, never a keyword.
 */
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

    /** Folded keywords, computed once; the raw keywords stay user config. */
    internal val foldedKeywords: List<String> =
        this.keywords.map { NotificationRules.fold(it) }.filter { it.isNotEmpty() }

    /** False for Private Space rules: they must never enter backup/export. */
    val isBackupEligible: Boolean
        get() = profile != ProfileKind.Private

    override fun toString(): String =
        "NotificationRule(id=$id, profile=$profile, enabled=$enabled, " +
            "delivery=$delivery, packages=${packageNames.size}, " +
            "keywords=${keywords.size}, window=$window, " +
            "snoozed=${snoozeUntilEpochMs != null})"
}

/**
 * The in-memory matching input for one notification. [title] and [text]
 * are read once by the matcher and retained nowhere else; callers must
 * not persist, log or back up this object. [minuteOfDay] is the local
 * time of day at posting, computed by the caller in the device time zone,
 * so DST is the caller's one conversion and this model stays pure.
 * [toString] redacts everything identifying: no package, no title, no
 * text, for every profile.
 */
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

/**
 * The decision. Content-free by construction: no package, no title, no
 * text. [matchedRuleId] is null when no rule matched and also when the
 * matching rule is a Private Space rule, so even the existence of a
 * private rule is not revealed to anything that logs decisions.
 * [snoozeUntilEpochMs] is set only for [NotificationDelivery.Snoozed].
 */
data class NotificationDecision(
    val delivery: NotificationDelivery,
    val reason: NotificationDecisionReason,
    val matchedRuleId: String?,
    val snoozeUntilEpochMs: Long? = null,
)

object NotificationRules {
    /** Bounds on user/restored input so evaluation work stays trivial. */
    const val MAX_RULES: Int = 200
    const val MAX_PACKAGES_PER_RULE: Int = 100
    const val MAX_KEYWORDS_PER_RULE: Int = 20
    const val MAX_KEYWORD_CHARS: Int = 64
    const val MAX_CONTENT_CHARS: Int = 2_000

    /**
     * Decides delivery for [notification] at [nowEpochMs]. First matching
     * rule wins; no match is [NotificationDelivery.Show]. The result
     * retains nothing of the notification's content or package.
     */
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

    /**
     * The rules that may be written to backup or an export file. Private
     * Space rules are dropped entirely, so no private package name (or
     * keyword aimed at private content) can leave the device that way.
     */
    fun backupEligibleRules(rules: List<NotificationRule>): List<NotificationRule> =
        rules.take(MAX_RULES).filter { it.isBackupEligible }

    /**
     * A private rule matches only private notifications; any other rule
     * matches only non-private notifications. Work and Clone rules match
     * their own profile only, so a personal rule cannot silence work mail
     * by package name alone.
     */
    private fun profileMatches(
        ruleProfile: ProfileKind,
        notificationProfile: ProfileKind,
    ): Boolean = ruleProfile == notificationProfile

    private fun foldContent(notification: NotificationMetadata): String {
        val title = notification.title?.take(MAX_CONTENT_CHARS).orEmpty()
        val text = notification.text?.take(MAX_CONTENT_CHARS).orEmpty()
        // Newline separator: a keyword cannot match across the boundary.
        return fold(title) + "\n" + fold(text)
    }

    /**
     * Case- and diacritic-folding for keyword matching: NFD decomposition,
     * combining marks removed, lower case with [Locale.ROOT] so the
     * result does not depend on the device locale (no Turkish-i surprise).
     * Letters that do not decompose (ø, ł, ß) are left as they are.
     */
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
