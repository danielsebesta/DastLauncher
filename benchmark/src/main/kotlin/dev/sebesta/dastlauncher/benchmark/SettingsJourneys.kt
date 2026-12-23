package dev.sebesta.dastlauncher.benchmark

import android.content.Intent
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

private const val SWIPE_STEPS = 12
private const val SWIPE_FROM_PERCENT = 75
private const val SWIPE_TO_PERCENT = 25
private const val PERCENT = 100

internal fun MacrobenchmarkScope.showSettings() = startActivityAndWait(
    Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER)
        .setClassName(TargetApp.PACKAGE, "${TargetApp.PACKAGE}.LauncherEntryPoint"),
)

internal fun MacrobenchmarkScope.openAppearanceSettings() = openSettingsSection(TargetApp.APPEARANCE)

internal fun MacrobenchmarkScope.openHomeSettings() = openSettingsSection(TargetApp.HOME)

private fun MacrobenchmarkScope.openSettingsSection(title: String) {
    val section = device.wait(Until.findObject(By.text(title)), TargetApp.WAIT_TIMEOUT_MILLIS)
    checkNotNull(section) { "Settings does not list $title" }.click()
    device.waitForIdle()
    val x = device.displayWidth / 2
    val from = device.displayHeight * SWIPE_FROM_PERCENT / PERCENT
    val to = device.displayHeight * SWIPE_TO_PERCENT / PERCENT
    device.swipe(x, from, x, to, SWIPE_STEPS)
    device.swipe(x, to, x, from, SWIPE_STEPS)
    device.pressBack()
    device.waitForIdle()
}
