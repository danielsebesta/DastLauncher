package dev.sebesta.dastlauncher.data.backup

enum class PopupContentBlock(val wire: String) {
    WIDGET("widget"),
    NOTIFICATIONS("notifications"),
    SHORTCUTS("shortcuts"),
}

data class PopupContentOverride(
    val app: AppReference,
    val hidden: Set<PopupContentBlock>,
)
