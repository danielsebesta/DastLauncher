package dev.sebesta.dastlauncher.core.gestures

internal val TestTimings = PlatformTimings(
    touchSlopDp = 8f,
    longPressTimeoutMs = 400L,
    doubleTapTimeoutMs = 300L,
    doubleTapSlopDp = 20f,
)

internal fun emptySpace(): GestureTouchContext = GestureTouchContext(origin = TouchOrigin.EmptySpace)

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
        velocityYDpPerS = releaseSpeedDpPerS,
    )
}
