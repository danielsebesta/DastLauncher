package dev.sebesta.dastlauncher.core.widgets

/**
 * Personal and work placements can be saved. Private Space is a value only so export and restore can drop it:
 * DastLauncher stores nothing about Private Space, and a record that reaches the codec by mistake must not leak.
 */
enum class WidgetProfileKind {
    Personal,
    Work,
    PrivateSpace,
}
