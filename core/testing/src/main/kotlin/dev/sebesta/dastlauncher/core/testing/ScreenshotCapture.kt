package dev.sebesta.dastlauncher.core.testing

import android.annotation.SuppressLint
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.core.graphics.get
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage

private const val SETTLED_CAPTURE_MAX_ATTEMPTS = 20
private const val SETTLED_CAPTURE_RETRY_DELAY_MS = 100L
private const val CAPTURE_SAMPLE_STEP_PX = 16
private const val ALPHA_CHANNEL_SHIFT = 24

private const val PURE_WHITE_ARGB = -1

fun SemanticsNodeInteraction.captureRoboImageWhenSettled(
    filePath: String,
    roborazziOptions: RoborazziOptions,
    waitForIdle: () -> Unit,
) {
    pollSettledCapture(waitForIdle)
    captureRoboImage(filePath = filePath, roborazziOptions = roborazziOptions)
}

fun SemanticsNodeInteraction.captureNodeImageWhenSettled(waitForIdle: () -> Unit): Bitmap =
    pollSettledCapture(waitForIdle) ?: captureToImage().asAndroidBitmap()

private fun SemanticsNodeInteraction.pollSettledCapture(waitForIdle: () -> Unit): Bitmap? {
    var lastBitmap: Bitmap? = null
    for (attempt in 1..SETTLED_CAPTURE_MAX_ATTEMPTS) {
        waitForIdle()
        val bitmap = captureToImage().asAndroidBitmap()
        val blank = isBlankCaptureSamples(captureSamples(bitmap))
        if (blank) {
            redraw()
        } else if (lastBitmap?.sameAs(bitmap) == true) {
            return bitmap
        }
        lastBitmap = bitmap
        if (attempt < SETTLED_CAPTURE_MAX_ATTEMPTS) Thread.sleep(SETTLED_CAPTURE_RETRY_DELAY_MS)
    }
    return lastBitmap
}

@SuppressLint("VisibleForTests")
private fun SemanticsNodeInteraction.redraw() {
    (fetchSemanticsNode().root as? ViewRootForTest)?.view?.rootView?.invalidate()
}

internal fun captureSamples(bitmap: Bitmap): List<Int> {
    val samples = mutableListOf<Int>()
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            samples.add(bitmap[x, y])
            x += CAPTURE_SAMPLE_STEP_PX
        }
        y += CAPTURE_SAMPLE_STEP_PX
    }
    return samples
}

internal fun isBlankCaptureSamples(samples: List<Int>): Boolean =
    samples.all(::isBlankPixel) || samples.distinct().size <= 1

internal fun isBlankPixel(argb: Int): Boolean =
    argb == PURE_WHITE_ARGB || argb ushr ALPHA_CHANNEL_SHIFT == 0
