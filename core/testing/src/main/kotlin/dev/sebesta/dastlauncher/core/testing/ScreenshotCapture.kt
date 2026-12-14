package dev.sebesta.dastlauncher.core.testing

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.core.graphics.get
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage

private const val SETTLED_CAPTURE_MAX_ATTEMPTS = 20
private const val SETTLED_CAPTURE_RETRY_DELAY_MS = 100L
private const val CAPTURE_SAMPLE_STEP_PX = 16
private const val ALPHA_CHANNEL_SHIFT = 24

/** 0xFFFFFFFF as a signed ARGB int: the opaque white an unswapped Robolectric surface copies back as. */
private const val PURE_WHITE_ARGB = -1

/**
 * Captures this node with Roborazzi once its surface has settled, instead of trusting the first copy.
 *
 * Under Robolectric, `captureToImage` forces no redraw and `PixelCopy` may hand back the window surface
 * before the native render thread has swapped the new frame in, while `waitForIdle` only promises Compose
 * idle. Roborazzi's own capture copies that same surface, so under machine load a screenshot can compare a
 * blank frame against its golden and flake, even though the scene it should have recorded was already
 * composed (the mechanism behind the poll in `HomeBackgroundTest`). The stale copy is not reliably pure
 * white: it is the uniform window background (#FAFAFA under Robolectric), which a white-only check would
 * wave through as settled.
 *
 * This polls a probe capture first: [waitForIdle], capture, and repeat while the capture has not settled,
 * sleeping [SETTLED_CAPTURE_RETRY_DELAY_MS] between attempts so a burst of captures cannot finish before a
 * loaded render thread swaps the frame in. Settled means the sampled pixels carry a picture (not all pure
 * white, not all transparent, not a single uniform colour) and are unchanged since the previous probe, so
 * an early stage of a frame still being drawn is not mistaken for the finished one. The poll is bounded by
 * [SETTLED_CAPTURE_MAX_ATTEMPTS] probes: a scene that legitimately renders blank-ish or keeps changing
 * still reaches the Roborazzi capture below after the last probe, so nothing is spun on forever and
 * nothing is masked.
 *
 * The helper asserts nothing. The single `captureRoboImage` call at the end is the only verdict, with the
 * same file and options the node was captured with before, so a genuine blank or wrong capture still fails
 * (or records) exactly as it did without the poll.
 */
fun SemanticsNodeInteraction.captureRoboImageWhenSettled(
    filePath: String,
    roborazziOptions: RoborazziOptions,
    waitForIdle: () -> Unit,
) {
    var previousSamples: List<Int>? = null
    for (attempt in 1..SETTLED_CAPTURE_MAX_ATTEMPTS) {
        waitForIdle()
        val samples = captureSamples(captureToImage().asAndroidBitmap())
        if (!isBlankCaptureSamples(samples) && samples == previousSamples) break
        previousSamples = samples
        if (attempt < SETTLED_CAPTURE_MAX_ATTEMPTS) Thread.sleep(SETTLED_CAPTURE_RETRY_DELAY_MS)
    }
    captureRoboImage(filePath = filePath, roborazziOptions = roborazziOptions)
}

/**
 * The pixels a capture is judged by, every [CAPTURE_SAMPLE_STEP_PX] in both axes.
 *
 * Stride sampling is enough for both blank checks: a stale surface is uniform, so any sample shows it,
 * and stability compares the same fixed positions from probe to probe.
 */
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

/**
 * True when sampled pixels carry no picture yet: every one is pure white or fully transparent, or they are
 * all the same colour (the uniform window background an unswapped surface copies back as). An empty sample
 * (a zero-size capture) is blank too.
 */
internal fun isBlankCaptureSamples(samples: List<Int>): Boolean =
    samples.all(::isBlankPixel) || samples.distinct().size <= 1

/** True when [argb] carries no picture: fully transparent (any RGB bits), or the pure white of an unswapped surface. */
internal fun isBlankPixel(argb: Int): Boolean =
    argb == PURE_WHITE_ARGB || argb ushr ALPHA_CHANNEL_SHIFT == 0
