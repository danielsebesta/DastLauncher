package dev.sebesta.dastlauncher.benchmark

import android.os.SystemClock
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

private const val SKIPS = 4
private const val SETTLE_MILLIS = 700L

internal fun MacrobenchmarkScope.awaitMediaCard() {
    val next = device.wait(Until.hasObject(By.desc(TargetApp.NEXT_TRACK)), TargetApp.WAIT_TIMEOUT_MILLIS)
    check(next == true) { "The media card is not shown" }
}

internal fun MacrobenchmarkScope.skipTracks() {
    repeat(SKIPS) {
        device.findObject(By.desc(TargetApp.NEXT_TRACK)).click()
        SystemClock.sleep(SETTLE_MILLIS)
    }
}
