package dev.sebesta.dastlauncher.core.model

data class NoticeOptions(
    val packageName: String,
    val appName: String,
    val channelId: String? = null,
    val channelName: String? = null,
    val appRule: NoticeRule = NoticeRule.Default,
    val channelRule: NoticeRule = NoticeRule.Default,
    val hasChannelRules: Boolean = false,
    val collectionEnabled: Boolean = false,
    val channels: List<NoticeChannelRule> = emptyList(),
) {
    val effective: NoticeRule
        get() = when {
            appRule == NoticeRule.Normal -> NoticeRule.Normal
            channelRule != NoticeRule.Default -> channelRule
            else -> appRule
        }

    override fun toString() = "NoticeOptions(appRule=$appRule, channelRule=$channelRule)"
}
