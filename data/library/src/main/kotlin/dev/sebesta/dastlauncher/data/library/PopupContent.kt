package dev.sebesta.dastlauncher.data.library

enum class PopupContentBlock {
    Widget,
    Notifications,
    Shortcuts,
}

data class PopupContentOverride(
    val key: AppKey,
    val hidden: Set<PopupContentBlock>,
)
