package dev.sebesta.dastlauncher.core.model

data class NoticeRuleChange(
    val target: NoticeOptions,
    val rule: NoticeRule,
    val wholeApp: Boolean,
    val resetChannels: Boolean = false,
    val resetChannel: NoticeChannelRule? = null,
) {
    override fun toString() = "NoticeRuleChange(rule=$rule, wholeApp=$wholeApp)"
}
