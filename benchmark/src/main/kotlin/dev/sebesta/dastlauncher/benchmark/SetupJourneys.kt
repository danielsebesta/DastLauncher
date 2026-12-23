package dev.sebesta.dastlauncher.benchmark

import android.content.Intent
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

private const val MAX_ACTIONS = 40
private const val ACTION_MILLIS = 700L
private const val SCROLL_STEPS = 20
private const val SCROLL_FROM_PERCENT = 70
private const val SCROLL_TO_PERCENT = 35
private const val PERCENT = 100

private val FRESH = By.text("Start fresh")
private val NOT_NOW = By.text("Don't use now")
private val DECISIONS_LEFT = By.text(Pattern.compile(".*decision(s)? left"))
private val NO_FAVORITES = By.text("0 apps selected")
private val FAVORITE_ROW = By.checkable(true).checked(false)
private val ADVANCE = By.text(Pattern.compile("Get started|Continue|Go to my home screen"))

internal fun prepareCompletedHome() {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val device = UiDevice.getInstance(instrumentation)
    device.executeShellCommand("cmd package set-home-activity ${TargetApp.PACKAGE}/.HomeActivity")
    device.executeShellCommand("cmd role add-role-holder android.app.role.HOME ${TargetApp.PACKAGE}")
    val intent = Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_HOME)
        .setPackage(TargetApp.PACKAGE)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    instrumentation.context.startActivity(intent)
    device.waitForIdle()
    finishSetupOn(device)
    device.executeShellCommand("am force-stop ${TargetApp.PACKAGE}")
    device.waitForIdle()
}

internal fun MacrobenchmarkScope.finishSetupIfShown() = finishSetupOn(device)

private fun finishSetupOn(device: UiDevice) {
    device.wait(Until.hasObject(ADVANCE), ACTION_MILLIS)
    var pickedFresh = false
    repeat(MAX_ACTIONS) {
        if (device.hasObject(By.res(TargetApp.RAIL))) return
        val notNow = device.findObject(NOT_NOW)
        val fresh = if (pickedFresh) null else device.findObject(FRESH)
        val waitingForDecision = device.hasObject(DECISIONS_LEFT)
        val firstFavorite = if (device.hasObject(NO_FAVORITES)) device.findObject(FAVORITE_ROW) else null
        val waitingForFavorite = device.hasObject(NO_FAVORITES)
        val advance = if (waitingForDecision || waitingForFavorite) {
            null
        } else {
            device.findObject(ADVANCE)?.takeIf(::isControlEnabled)
        }
        when {
            notNow != null -> notNow.click()

            fresh != null -> {
                fresh.click()
                pickedFresh = true
            }

            firstFavorite != null -> firstFavorite.click()

            advance != null -> advance.click()

            else -> scrollSetup(device)
        }
        device.waitForIdle()
        device.wait(Until.hasObject(By.res(TargetApp.RAIL)), ACTION_MILLIS)
    }
    error("The setup guide did not reach the home screen")
}

private fun isControlEnabled(node: UiObject2): Boolean {
    var current: UiObject2? = node
    while (current != null) {
        if (!current.isEnabled) return false
        if (current.isClickable) return true
        current = current.parent
    }
    return true
}

private fun scrollSetup(device: UiDevice) {
    val x = device.displayWidth / 2
    val from = device.displayHeight * SCROLL_FROM_PERCENT / PERCENT
    val to = device.displayHeight * SCROLL_TO_PERCENT / PERCENT
    device.swipe(x, from, x, to, SCROLL_STEPS)
}
