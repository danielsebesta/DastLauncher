package dev.sebesta.dastlauncher.core.settings

/** Actions the home gestures and Home-while-home can be bound to. */
enum class GestureAction {
    Nothing,
    OpenSearch,
    OpenAppList,
    OpenWidgetPage,
    OpenHomeMenu,
    NotificationShade,
    QuickSettings,
    LockScreen,
    OpenSettings,

    /** The chosen app is stored with the binding. Lock-out only needs to know this is not Open search. */
    OpenAnApp,
}
