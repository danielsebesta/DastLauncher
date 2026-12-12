package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

private const val EDGE_INSET = 8
private const val EDGE_DIVISOR = 5
private const val FLINGS = 4
private const val SWEEPS = 2
private const val SWIPE_STEPS = 20

/**
 * The journeys the benchmarks measure and the profile generator walks: opening a section from the rail, scrolling the
 * app list, and scrubbing the rail. Each waits for its node and fails when it never appears, because a silent no-op
 * would report timings for a screen that never did anything.
 */
internal fun MacrobenchmarkScope.openAppListSection() {
    // The app list is composed only once a rail entry parks it, and a tap on the rail is that selection.
    awaitRail().click()
}

internal fun MacrobenchmarkScope.scrollAppList() {
    val appList = awaitAppList()
    appList.setGestureMargin(device.displayWidth / EDGE_DIVISOR)
    repeat(FLINGS) { appList.fling(Direction.DOWN) }
}

internal fun MacrobenchmarkScope.scrubRail() {
    val strip = awaitRail().visibleBounds
    val x = (strip.left + strip.right) / 2
    val top = strip.top + EDGE_INSET
    val bottom = strip.bottom - EDGE_INSET
    repeat(SWEEPS) {
        device.swipe(x, bottom, x, top, SWIPE_STEPS)
        device.swipe(x, top, x, bottom, SWIPE_STEPS)
    }
}

private fun MacrobenchmarkScope.awaitRail(): UiObject2 = await(TargetApp.RAIL)

private fun MacrobenchmarkScope.awaitAppList(): UiObject2 = await(TargetApp.APP_LIST)

private fun MacrobenchmarkScope.await(tag: String): UiObject2 =
    device.wait(Until.findObject(By.res(tag)), TargetApp.WAIT_TIMEOUT_MILLIS)
        ?: error("No node is tagged $tag, so the home screen is not showing it")
