package dev.sebesta.dastlauncher.core.ui.input

/** What a hardware key or gamepad button asks of the launcher, beyond moving focus and activating it. */
enum class LauncherKeyAction {
    /** Close what is open: a popup, the app list, search. Escape and gamepad B. */
    Dismiss,

    /** The long-press equivalent for whatever has focus: a row's popup, or home's menu on empty space. */
    ContextMenu,

    /** Home's menu, the one an empty-space long-press opens. Gamepad Start. */
    HomeMenu,

    /** Open search. Gamepad Y and Select. */
    Search,

    /** One section back on the list. Gamepad L1 and Page Up. */
    PreviousSection,

    /** One section forward on the list. Gamepad R1 and Page Down. */
    NextSection,

    /** Back to the favourites at the top. The Home key. */
    FirstSection,

    /** On to the last section. The End key. */
    LastSection,
}
