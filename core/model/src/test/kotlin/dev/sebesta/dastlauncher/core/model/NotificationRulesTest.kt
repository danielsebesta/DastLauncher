package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationRulesTest {
    private fun notification(
        packageName: String = "com.example.mail",
        profile: ProfileKind = ProfileKind.Personal,
        title: String? = "Invoice",
        text: String? = "Your invoice is ready",
        minuteOfDay: Int = 12 * 60,
    ) = NotificationMetadata(
        packageName = packageName,
        profile = profile,
        title = title,
        text = text,
        postedAtEpochMs = 1_000,
        minuteOfDay = minuteOfDay,
    )

    private fun rule(
        id: String = "rule-1",
        packages: List<String> = listOf("com.example.mail"),
        keywords: List<String> = emptyList(),
        delivery: NotificationDelivery = NotificationDelivery.SummaryOnly,
        window: NotificationTimeWindow? = null,
        snoozeUntil: Long? = null,
        profile: ProfileKind = ProfileKind.Personal,
        enabled: Boolean = true,
    ) = NotificationRule(
        id = id,
        packageNames = packages,
        keywords = keywords,
        delivery = delivery,
        window = window,
        snoozeUntilEpochMs = snoozeUntil,
        profile = profile,
        enabled = enabled,
    )

    @Test
    fun noMatchingRuleShows() {
        val decision = NotificationRules.evaluate(
            listOf(rule(packages = listOf("com.example.other"))),
            notification(),
            nowEpochMs = 2_000,
        )
        assertEquals(NotificationDelivery.Show, decision.delivery)
        assertEquals(NotificationDecisionReason.NoRuleMatched, decision.reason)
        assertNull(decision.matchedRuleId)
    }

    @Test
    fun emptyPackageAndKeywordFiltersMatchAnything() {
        val decision = NotificationRules.evaluate(
            listOf(rule(packages = emptyList(), delivery = NotificationDelivery.Suppressed)),
            notification(packageName = "org.example.anything", title = null, text = null),
            nowEpochMs = 2_000,
        )
        assertEquals(NotificationDelivery.Suppressed, decision.delivery)
        assertEquals("rule-1", decision.matchedRuleId)
    }

    @Test
    fun packageMatchIsExactAndCaseSensitive() {
        val rules = listOf(rule(packages = listOf("Com.Example.Mail")))
        val decision = NotificationRules.evaluate(rules, notification(), nowEpochMs = 2_000)
        assertEquals(NotificationDelivery.Show, decision.delivery)
    }

    @Test
    fun keywordMatchingIgnoresCaseAndDiacritics() {
        val rules = listOf(rule(keywords = listOf("zprava")))
        val decision = NotificationRules.evaluate(
            rules,
            notification(title = "Nová ZPRÁVA", text = null),
            nowEpochMs = 2_000,
        )
        assertEquals(NotificationDelivery.SummaryOnly, decision.delivery)
        // And the folded keyword matches plain text too.
        val rules2 = listOf(rule(keywords = listOf("Příliš")))
        val decision2 = NotificationRules.evaluate(
            rules2,
            notification(title = null, text = "prilis mnoho"),
            nowEpochMs = 2_000,
        )
        assertEquals(NotificationDelivery.SummaryOnly, decision2.delivery)
    }

    @Test
    fun keywordMustAppearAndCannotSpanTitleTextBoundary() {
        val rules = listOf(rule(keywords = listOf("invoice")))
        assertEquals(
            NotificationDelivery.Show,
            NotificationRules.evaluate(
                rules,
                notification(title = "Hello", text = "nothing here"),
                nowEpochMs = 2_000,
            ).delivery,
        )
        val spanning = listOf(rule(keywords = listOf("invoiceready")))
        assertEquals(
            NotificationDelivery.Show,
            NotificationRules.evaluate(
                spanning,
                notification(title = "invoice", text = "ready"),
                nowEpochMs = 2_000,
            ).delivery,
        )
    }

    @Test
    fun overnightWindowWraps() {
        val window = NotificationTimeWindow.of(22, 0, 7, 0)
        assertTrue(window.contains(22 * 60))
        assertTrue(window.contains(23 * 60 + 30))
        assertTrue(window.contains(0))
        assertTrue(window.contains(6 * 60 + 59))
        assertFalse(window.contains(7 * 60))
        assertFalse(window.contains(12 * 60))
        assertFalse(window.contains(21 * 60 + 59))
    }

    @Test
    fun sameDayWindowAndAllDayWindow() {
        val window = NotificationTimeWindow.of(9, 0, 17, 0)
        assertTrue(window.contains(9 * 60))
        assertFalse(window.contains(17 * 60))
        val allDay = NotificationTimeWindow.of(8, 0, 8, 0)
        assertTrue(allDay.isAllDay)
        assertTrue(allDay.contains(0))
        assertTrue(allDay.contains(23 * 60 + 59))
    }

    @Test
    fun outsideWindowFallsThroughToLaterRule() {
        val rules = listOf(
            rule(
                id = "night",
                delivery = NotificationDelivery.Suppressed,
                window = NotificationTimeWindow.of(22, 0, 7, 0),
            ),
            rule(id = "always", delivery = NotificationDelivery.SummaryOnly),
        )
        val midday = NotificationRules.evaluate(
            rules,
            notification(minuteOfDay = 12 * 60),
            nowEpochMs = 2_000,
        )
        assertEquals("always", midday.matchedRuleId)
        val night = NotificationRules.evaluate(
            rules,
            notification(minuteOfDay = 23 * 60),
            nowEpochMs = 2_000,
        )
        assertEquals(NotificationDelivery.Suppressed, night.delivery)
        assertEquals("night", night.matchedRuleId)
    }

    @Test
    fun firstMatchingRuleWinsAndDisabledRulesAreSkipped() {
        val rules = listOf(
            rule(id = "off", delivery = NotificationDelivery.Suppressed, enabled = false),
            rule(id = "first", delivery = NotificationDelivery.SummaryOnly),
            rule(id = "second", delivery = NotificationDelivery.Suppressed),
        )
        val decision = NotificationRules.evaluate(rules, notification(), nowEpochMs = 2_000)
        assertEquals("first", decision.matchedRuleId)
    }

    @Test
    fun activeSnoozeWinsEvenOutsideWindowAndExpires() {
        val rules = listOf(
            rule(
                delivery = NotificationDelivery.Suppressed,
                window = NotificationTimeWindow.of(22, 0, 7, 0),
                snoozeUntil = 10_000,
            ),
        )
        val snoozed = NotificationRules.evaluate(
            rules,
            notification(minuteOfDay = 12 * 60),
            nowEpochMs = 9_999,
        )
        assertEquals(NotificationDelivery.Snoozed, snoozed.delivery)
        assertEquals(NotificationDecisionReason.RuleSnoozed, snoozed.reason)
        assertEquals(10_000L, snoozed.snoozeUntilEpochMs)
        // At the deadline the snooze is over; midday is outside the window.
        val after = NotificationRules.evaluate(
            rules,
            notification(minuteOfDay = 12 * 60),
            nowEpochMs = 10_000,
        )
        assertEquals(NotificationDelivery.Show, after.delivery)
        assertNull(after.snoozeUntilEpochMs)
    }

    @Test
    fun profilesDoNotCrossMatch() {
        val personal = listOf(rule())
        assertEquals(
            NotificationDelivery.Show,
            NotificationRules.evaluate(
                personal,
                notification(profile = ProfileKind.Work),
                nowEpochMs = 2_000,
            ).delivery,
        )
        assertEquals(
            NotificationDelivery.Show,
            NotificationRules.evaluate(
                personal,
                notification(profile = ProfileKind.Private),
                nowEpochMs = 2_000,
            ).delivery,
        )
    }

    @Test
    fun privateRuleMatchesPrivatelyAndDecisionRevealsNothing() {
        val privateRule = rule(
            id = "secret-rule",
            packages = listOf("com.example.secretapp"),
            keywords = listOf("secretword"),
            delivery = NotificationDelivery.Suppressed,
            profile = ProfileKind.Private,
        )
        val decision = NotificationRules.evaluate(
            listOf(privateRule),
            notification(
                packageName = "com.example.secretapp",
                profile = ProfileKind.Private,
                title = "secretword here",
                text = "body",
            ),
            nowEpochMs = 2_000,
        )
        assertEquals(NotificationDelivery.Suppressed, decision.delivery)
        assertNull(decision.matchedRuleId)
        assertFalse(decision.toString().contains("secret"))
        assertFalse(privateRule.toString().contains("secretapp"))
        assertFalse(privateRule.toString().contains("secretword"))
        assertFalse(privateRule.isBackupEligible)
    }

    @Test
    fun backupEligibleRulesExcludePrivate() {
        val rules = listOf(
            rule(id = "a"),
            rule(id = "b", profile = ProfileKind.Private),
            rule(id = "c", profile = ProfileKind.Work),
        )
        assertEquals(
            listOf("a", "c"),
            NotificationRules.backupEligibleRules(rules).map { it.id },
        )
    }

    @Test
    fun toStringsNeverContainContentPackagesOrKeywords() {
        val metadata = notification(
            packageName = "com.example.mail",
            title = "Private title",
            text = "Private body",
        )
        assertFalse(metadata.toString().contains("Private"))
        assertFalse(metadata.toString().contains("com.example.mail"))
        val r = rule(keywords = listOf("invoice"))
        assertFalse(r.toString().contains("invoice"))
        assertFalse(r.toString().contains("com.example.mail"))
    }

    @Test
    fun inputsAreSanitisedAndCapped() {
        val r = NotificationRule(
            id = "x",
            packageNames = listOf(" com.example.a ", "", "com.example.a"),
            keywords = listOf("  invoice ", "", "invoice") +
                (1..30).map { "kw$it" } +
                listOf("k".repeat(200)),
            delivery = NotificationDelivery.Show,
        )
        assertEquals(setOf("com.example.a"), r.packageNames)
        assertEquals(NotificationRules.MAX_KEYWORDS_PER_RULE, r.keywords.size)
        assertTrue(r.keywords.all { it.length <= NotificationRules.MAX_KEYWORD_CHARS })
    }

    @Test
    fun contentSearchIsBounded() {
        val rules = listOf(rule(keywords = listOf("needle")))
        val buried = "a".repeat(NotificationRules.MAX_CONTENT_CHARS + 10) + "needle"
        assertEquals(
            NotificationDelivery.Show,
            NotificationRules.evaluate(
                rules,
                notification(title = null, text = buried),
                nowEpochMs = 2_000,
            ).delivery,
        )
    }
}
