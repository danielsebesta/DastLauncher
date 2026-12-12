package dev.sebesta.dastlauncher.core.gestures

/** The seven gestures whose actions the user can change. Back and empty-space sideways swipes are not among them. */
enum class ConfigurableGesture {
    SwipeUp,
    SwipeDown,
    DoubleTap,
    LongPress,
    RowSwipeTowardThumb,
    RowSwipeTowardOther,
    HomeWhileHome,
}
