package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

private const val EDGE_INSET = 8
private const val EDGE_DIVISOR = 5
private const val FLINGS = 4
private const val SWEEPS = 2
private const val SWIPE_STEPS = 20
private const val FLING_STEPS = 12
private const val SWIPE_FROM_PERCENT = 75
private const val SWIPE_TO_PERCENT = 25
private const val PERCENT = 100
private const val SCRUB_REACH_PERCENT = 80

/**
 * The journeys the benchmarks measure and the profile generator walks: opening a section from the rail, scrolling the
 * app list, and scrubbing the rail. Each waits for its node and fails when it never appears, because a silent no-op
 * would report timings for a screen that never did anything.
 */
internal fun MacrobenchmarkScope.openAppListSection() {
    // The app list is composed only once a rail entry parks it, and a tap on the rail is that selection.
    awaitRail().click()
}

/**
 * A fresh install opens the setup's last page first; "Start empty" finishes it so the home screen shows. Does nothing
 * when the home screen is already up.
 */
internal fun MacrobenchmarkScope.finishOnboardingIfShown() {
    device.wait(Until.findObject(By.text(TargetApp.ONBOARDING_START_EMPTY)), TargetApp.WAIT_TIMEOUT_MILLIS)?.click()
}

internal fun MacrobenchmarkScope.scrollAppList() {
    // The list recomposes as the apps load, which stales any held node, so the flicks are plain swipes on the screen.
    awaitAppList()
    val x = device.displayWidth / EDGE_DIVISOR
    val from = device.displayHeight * SWIPE_FROM_PERCENT / PERCENT
    val to = device.displayHeight * SWIPE_TO_PERCENT / PERCENT
    repeat(FLINGS) { device.swipe(x, from, x, to, FLING_STEPS) }
}

internal fun MacrobenchmarkScope.scrubRail() {
    val strip = awaitRail().visibleBounds
    val x = (strip.left + strip.right) / 2
    val top = strip.top + EDGE_INSET
    // The rail ends in the Settings glyph, which opens Settings on release, so the sweeps stop short of it.
    val bottom = strip.top + (strip.height() * SCRUB_REACH_PERCENT / PERCENT)
    repeat(SWEEPS) {
        device.swipe(x, bottom, x, top, SWIPE_STEPS)
        device.swipe(x, top, x, bottom, SWIPE_STEPS)
    }
}

private fun MacrobenchmarkScope.awaitRail(): UiObject2 = await(TargetApp.RAIL)

private fun MacrobenchmarkScope.awaitAppList(): UiObject2 = await(TargetApp.APP_LIST)

// A run can start with another page on top, such as Settings left open by the iteration before; Home brings the
// home screen back before the wait is given up.
private fun MacrobenchmarkScope.await(tag: String): UiObject2 =
    find(tag) ?: run {
        device.pressHome()
        find(tag)
    } ?: error("No node is tagged $tag, so the home screen is not showing it")

private fun MacrobenchmarkScope.find(tag: String): UiObject2? =
    device.wait(Until.findObject(By.res(tag)), TargetApp.WAIT_TIMEOUT_MILLIS)
