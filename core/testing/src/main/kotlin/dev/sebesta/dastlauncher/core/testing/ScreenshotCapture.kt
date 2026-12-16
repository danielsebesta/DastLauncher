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
 *
 * The verdict stays a fresh Roborazzi window read on purpose: for nodes inside dialogs, sheets and other
 * secondary windows `captureToImage` and Roborazzi resolve different windows and their pixels differ, so
 * the verified probe bitmap is not interchangeable there. Scenes that need the verified image as the
 * verdict use [captureNodeImageWhenSettled] instead.
 */
fun SemanticsNodeInteraction.captureRoboImageWhenSettled(
    filePath: String,
    roborazziOptions: RoborazziOptions,
    waitForIdle: () -> Unit,
) {
    pollSettledCapture(waitForIdle)
    captureRoboImage(filePath = filePath, roborazziOptions = roborazziOptions)
}

/**
 * Returns this node's capture once its surface has settled, for callers whose verdict must be the image
 * the poll verified rather than a fresh window read.
 *
 * Same poll as [captureRoboImageWhenSettled], but the settled bitmap is returned instead of discarded:
 * on SDK 37 Robolectric's real draw traversals can leave the window surface stale between the last
 * probe and a later `PixelCopy` (the residual of robolectric/robolectric#11392 after the 2 ms
 * frame-drop fix), so a scene that settled can still compare a blank frame when the verdict re-reads
 * the surface. The probe reads the same window region a node capture crops to, so the pixels are
 * identical for scenes in the main window. A scene that never settles returns the last probe, so a
 * genuine blank still fails against its golden exactly as before.
 */
fun SemanticsNodeInteraction.captureNodeImageWhenSettled(waitForIdle: () -> Unit): Bitmap =
    pollSettledCapture(waitForIdle) ?: captureToImage().asAndroidBitmap()

/**
 * The shared settle poll: [waitForIdle], capture, repeat while the capture has not settled, and return
 * the bitmap once it has — or the last probe when the poll is exhausted unsettled.
 */
private fun SemanticsNodeInteraction.pollSettledCapture(waitForIdle: () -> Unit): Bitmap? {
    var previousSamples: List<Int>? = null
    var lastBitmap: Bitmap? = null
    for (attempt in 1..SETTLED_CAPTURE_MAX_ATTEMPTS) {
        waitForIdle()
        val bitmap = captureToImage().asAndroidBitmap()
        lastBitmap = bitmap
        val samples = captureSamples(bitmap)
        if (!isBlankCaptureSamples(samples) && samples == previousSamples) return bitmap
        previousSamples = samples
        if (attempt < SETTLED_CAPTURE_MAX_ATTEMPTS) Thread.sleep(SETTLED_CAPTURE_RETRY_DELAY_MS)
    }
    return lastBitmap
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
