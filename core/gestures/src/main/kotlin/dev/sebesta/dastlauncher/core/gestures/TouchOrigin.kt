package dev.sebesta.dastlauncher.core.gestures

/** Where a touch began, as the home surface reports it. */
enum class TouchOrigin {
    EmptySpace,
    AppRow,
    RailStrip,
    WidgetDrag,
    SystemGestureRegion,
}
