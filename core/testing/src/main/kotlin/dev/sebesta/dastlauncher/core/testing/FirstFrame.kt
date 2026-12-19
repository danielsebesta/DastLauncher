package dev.sebesta.dastlauncher.core.testing

import android.graphics.Bitmap

private const val FIRST_FRAME_MAX_ATTEMPTS = 100
private const val FIRST_FRAME_RETRY_DELAY_MS = 100L

fun awaitFirstFrame(waitForIdle: () -> Unit, capture: () -> Bitmap, redraw: () -> Unit) {
    repeat(FIRST_FRAME_MAX_ATTEMPTS) {
        waitForIdle()
        if (!capture().isUniform()) return
        redraw()
        Thread.sleep(FIRST_FRAME_RETRY_DELAY_MS)
    }
}

private fun Bitmap.isUniform(): Boolean = captureSamples(this).distinct().size <= 1
