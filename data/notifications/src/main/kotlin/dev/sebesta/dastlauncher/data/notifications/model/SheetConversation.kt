package dev.sebesta.dastlauncher.data.notifications.model

data class SheetConversation(
    val group: Boolean,
    val messages: List<SheetMessage>,
) {
    override fun toString(): String = "SheetConversation(group=$group, messages=${messages.size})"
}
