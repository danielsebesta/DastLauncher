package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

private const val ROW_SWIPE_STEPS = 10
private const val ROW_SWIPE_SHARE = 3

private val APP_ROW = Pattern.compile("${TargetApp.APP_ROW_PREFIX}.*")

internal fun MacrobenchmarkScope.openRowPopup() {
    val row = middleRow()
    val bounds = row.visibleBounds
    val reach = bounds.width() / ROW_SWIPE_SHARE
    device.swipe(
        bounds.centerX() - reach / 2,
        bounds.centerY(),
        bounds.centerX() + reach,
        bounds.centerY(),
        ROW_SWIPE_STEPS,
    )
    device.waitForIdle()
}

internal fun MacrobenchmarkScope.closeRowPopup() {
    device.pressBack()
    device.waitForIdle()
}

internal fun MacrobenchmarkScope.launchAppFromList() {
    middleRow().click()
    device.wait(Until.gone(By.res(APP_ROW)), TargetApp.WAIT_TIMEOUT_MILLIS)
    device.pressHome()
    device.waitForIdle()
}

private fun MacrobenchmarkScope.middleRow(): UiObject2 {
    device.waitForIdle()
    val rows = device.wait(Until.findObjects(By.res(APP_ROW)), TargetApp.WAIT_TIMEOUT_MILLIS).orEmpty()
    check(rows.isNotEmpty()) { "The app list shows no rows" }
    return rows[rows.size / 2]
}
