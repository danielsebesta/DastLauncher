package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

private const val MAX_ACTIONS = 40
private const val ACTION_MILLIS = 700L
private const val SCROLL_STEPS = 20
private const val SCROLL_FROM_PERCENT = 70
private const val SCROLL_TO_PERCENT = 35
private const val PERCENT = 100

private val ANSWER = By.text(Pattern.compile("Start fresh|Don't use now"))
private val ADVANCE = By.text(Pattern.compile("Get started|Continue|Go to my home screen")).enabled(true)

internal fun MacrobenchmarkScope.finishSetupIfShown() {
    device.wait(Until.hasObject(ADVANCE), ACTION_MILLIS)
    repeat(MAX_ACTIONS) {
        if (device.hasObject(By.res(TargetApp.RAIL))) return
        val action = device.findObject(ADVANCE) ?: device.findObject(ANSWER)
        if (action == null) scrollSetup() else action.click()
        device.waitForIdle()
        device.wait(Until.hasObject(By.res(TargetApp.RAIL)), ACTION_MILLIS)
    }
    error("The setup guide did not reach the home screen")
}

private fun MacrobenchmarkScope.scrollSetup() {
    val x = device.displayWidth / 2
    val from = device.displayHeight * SCROLL_FROM_PERCENT / PERCENT
    val to = device.displayHeight * SCROLL_TO_PERCENT / PERCENT
    device.swipe(x, from, x, to, SCROLL_STEPS)
}
