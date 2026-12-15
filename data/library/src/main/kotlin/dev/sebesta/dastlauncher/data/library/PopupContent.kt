package dev.sebesta.dastlauncher.data.library

/** The blocks of the Row popup a per-app override can hide. */
enum class PopupContentBlock {
    Widget,
    Notifications,
    Shortcuts,
}

/**
 * The [hidden] blocks of [key]'s Row popup. An app with no row follows the default: every block shows.
 * Only personal and work entries can have one; a Private Space entry is never stored.
 */
data class PopupContentOverride(
    val key: AppKey,
    val hidden: Set<PopupContentBlock>,
)
