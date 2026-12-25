package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

private const val BACKS_TO_CLOSE = 3
private const val CLOSE_MILLIS = 700L

private val SEARCH_FIELD = By.clazz("android.widget.EditText")

internal fun MacrobenchmarkScope.openSearch(text: String = TargetApp.SEARCH_TEXT) {
    await(TargetApp.ACTION_BUTTON).click()
    val field = checkNotNull(device.wait(Until.findObject(SEARCH_FIELD), TargetApp.WAIT_TIMEOUT_MILLIS)) {
        "Search did not open"
    }
    text.indices.forEach { end ->
        field.text = text.substring(0, end + 1)
        device.waitForIdle()
    }
}

internal fun MacrobenchmarkScope.deleteSearchText() {
    val field = checkNotNull(device.findObject(SEARCH_FIELD)) { "Search is not open" }
    val text = field.text.orEmpty()
    text.indices.reversed().forEach { end ->
        field.text = text.substring(0, end)
        device.waitForIdle()
    }
}

internal fun MacrobenchmarkScope.closeSearch() {
    repeat(BACKS_TO_CLOSE) {
        if (device.hasObject(SEARCH_FIELD)) device.pressBack()
        device.wait(Until.gone(SEARCH_FIELD), CLOSE_MILLIS)
    }
    check(!device.hasObject(SEARCH_FIELD)) { "Search did not close" }
}
