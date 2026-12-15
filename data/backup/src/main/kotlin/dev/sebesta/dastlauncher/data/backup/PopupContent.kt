package dev.sebesta.dastlauncher.data.backup

/** The blocks of the Row popup a per-app override can hide, as the file names them. */
enum class PopupContentBlock(val wire: String) {
    WIDGET("widget"),
    NOTIFICATIONS("notifications"),
    SHORTCUTS("shortcuts"),
}

/** The [hidden] blocks of [app]'s Row popup. An app with no row follows the default: every block shows. */
data class PopupContentOverride(
    val app: AppReference,
    val hidden: Set<PopupContentBlock>,
)
