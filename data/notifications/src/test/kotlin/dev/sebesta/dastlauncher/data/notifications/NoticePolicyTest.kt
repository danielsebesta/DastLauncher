package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class NoticePolicyTest {
    private val app = NoticeOptions("org.chat", "Chat")
    private val news = app.copy(channelId = "news", channelName = "Updates")
    private val offers = app.copy(channelId = "promo", channelName = "Offers")
    private val policy = NoticePolicy().with(app, NoticeRule.Hide)
        .with(news, NoticeRule.Summary).with(offers, NoticeRule.Normal)
    private val labels = policy.channelNames(emptyMap(), sequenceOf(news, offers))
    private val settings = policy.forSettings(app, labels)
    private val reset = NoticeRuleChange(
        app,
        NoticeRule.Default,
        wholeApp = false,
        resetChannel = settings.channels.single { it.name == "Updates" },
    )

    @Test
    fun onlySelectedChannelReturnsToItsAppRule() {
        val updated = NoticePolicy(policy.changed(reset))
        assertEquals(NoticeRule.Hide, updated.apply(news).effective)
        assertEquals(NoticeRule.Normal, updated.apply(offers).effective)
        assertEquals("Offers", updated.forSettings(app, labels).channels.single().name)
        assertEquals(1, updated.channelNames(labels, emptySequence()).size)
    }

    @Test
    fun staleAndCrossPackageResetsAreIgnored() {
        val changed = policy.with(news, NoticeRule.Normal)
        assertEquals(NoticeRule.Normal, NoticePolicy(changed.changed(reset)).apply(news).effective)
        val foreign = reset.copy(target = app.copy(packageName = "org"))
        assertEquals(NoticeRule.Summary, NoticePolicy(policy.changed(foreign)).apply(news).effective)
    }

    @Test
    fun namesAreEphemeralAndRedacted() {
        val channels = policy.forSettings(app, emptyMap()).channels
        assertEquals(2, channels.size)
        channels.forEach { assertNull(it.name) }
        assertFalse("Updates" in settings.channels.toString())
        assertFalse("Updates" in reset.toString())
        assertFalse(
            "Updates" in
                policy.changed(reset.copy(resetChannel = settings.channels.single { it.name == "Offers" })).toString(),
        )
    }

    private fun NoticePolicy.with(target: NoticeOptions, rule: NoticeRule) =
        NoticePolicy(changed(NoticeRuleChange(target, rule, wholeApp = target.channelId == null)))
}
