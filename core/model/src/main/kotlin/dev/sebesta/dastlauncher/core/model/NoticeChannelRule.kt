package dev.sebesta.dastlauncher.core.model

data class NoticeChannelRule(
    val key: String,
    val name: String?,
    val rule: NoticeRule,
) {
    override fun toString() = "NoticeChannelRule(rule=$rule)"
}
