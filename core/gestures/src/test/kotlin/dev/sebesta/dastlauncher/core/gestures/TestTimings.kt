package dev.sebesta.dastlauncher.core.gestures

internal val TestTimings = PlatformTimings(
    touchSlopDp = 8f,
    longPressTimeoutMs = 400L,
    doubleTapTimeoutMs = 300L,
    doubleTapSlopDp = 20f,
)

internal fun emptySpace(
    canScrollUp: Boolean = false,
    canScrollDown: Boolean = false,
): GestureTouchContext = GestureTouchContext(
    origin = TouchOrigin.EmptySpace,
    canScrollUp = canScrollUp,
    canScrollDown = canScrollDown,
)

internal fun HomeGestureRecognizer.swipeUp(
    distanceDp: Float,
    releaseSpeedDpPerS: Float = 0f,
    context: GestureTouchContext = emptySpace(),
    startY: Float = 200f,
): GestureOutcome {
    onDown(xDp = 40f, yDp = startY, timeMs = 0L, context = context)
    onMove(xDp = 40f, yDp = startY - distanceDp, timeMs = 50L)
    return onUp(
        xDp = 40f,
        yDp = startY - distanceDp,
        timeMs = 100L,
        velocityXDpPerS = 0f,
        velocityYDpPerS = -releaseSpeedDpPerS,
    )
}

internal fun HomeGestureRecognizer.swipeDown(
    distanceDp: Float,
    releaseSpeedDpPerS: Float = 0f,
    context: GestureTouchContext = emptySpace(),
    startY: Float = 200f,
): GestureOutcome {
    onDown(xDp = 40f, yDp = startY, timeMs = 0L, context = context)
    onMove(xDp = 40f, yDp = startY + distanceDp, timeMs = 50L)
    return onUp(
        xDp = 40f,
        yDp = startY + distanceDp,
        timeMs = 100L,
        velocityXDpPerS = 0f,
        velocityYDpPerS = releaseSpeedDpPerS,
    )
}
