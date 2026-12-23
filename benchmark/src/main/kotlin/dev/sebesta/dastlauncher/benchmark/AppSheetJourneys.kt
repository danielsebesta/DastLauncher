package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

private const val MAX_ATTEMPTS = 3

private val APP_ROW_PATTERN = Pattern.compile("${TargetApp.APP_ROW_PREFIX}.*")

internal fun MacrobenchmarkScope.openAppSheet() {
    repeat(MAX_ATTEMPTS) { attempt ->
        device.waitForIdle()
        val rows = Until.findObjects(By.res(APP_ROW_PATTERN))
        val visible = device.wait(rows, TargetApp.WAIT_TIMEOUT_MILLIS).orEmpty()
        check(visible.isNotEmpty()) { "The app list shows no rows" }
        try {
            visible[visible.size / 2].longClick()
            device.waitForIdle()
            return
        } catch (stale: StaleObjectException) {
            if (attempt == MAX_ATTEMPTS - 1) throw stale
        }
    }
}

internal fun MacrobenchmarkScope.closeAppSheet() {
    device.pressBack()
    device.waitForIdle()
}
