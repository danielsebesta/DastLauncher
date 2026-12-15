package dev.sebesta.dastlauncher.core.designsystem.component

/** What a [ConnectedButtonGroup] tile does when pressed, which decides the semantics TalkBack announces. */
enum class ConnectedButtonKind {
    /** One of several exclusive options: radio button, `selected` state. */
    Choice,

    /** An independent on/off switch: checkbox, `checked` state. */
    Toggle,

    /** A one-shot command: plain button, no selection state, never drawn as selected. */
    Action,
}
