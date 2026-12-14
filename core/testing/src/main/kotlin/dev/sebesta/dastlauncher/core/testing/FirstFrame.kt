package dev.sebesta.dastlauncher.core.testing

import android.graphics.Bitmap

private const val FIRST_FRAME_MAX_ATTEMPTS = 100
private const val FIRST_FRAME_RETRY_DELAY_MS = 100L

/**
 * Waits until the window has drawn a first frame of the scene [capture] copies, calling [redraw] while it has not.
 *
 * Under Robolectric, and most often when several Gradle builds share the machine, the first frame of a scene is
 * sometimes not drawn into the window surface although Compose is idle: the surface stays the uniform window
 * background (#FAFAFA, even in dark theme). The shared `captureRoboImageWhenSettled` only waits and re-copies for
 * 2 s, and waiting alone never draws a frame that was not requested, so the golden comparison fails against a blank
 * picture. Invalidating the root view requests the missed draw; one retry was enough in every observed case.
 *
 * [redraw] belongs to the caller because only the test that owns the window knows how to ask it for a frame (for a
 * Compose test, invalidating its root view on the UI thread). A caller whose scene stacks translucent layers on
 * redraw (the home dim under Robolectric, whose emulated surface is not cleared between draws) requests at most
 * one frame that way and then only polls, so the layers cannot pile up.
 *
 * The function asserts nothing: a scene that never draws still reaches the assertion or Roborazzi comparison that
 * follows, which stays the only verdict, with the same file and zero tolerance.
 */
fun awaitFirstFrame(waitForIdle: () -> Unit, capture: () -> Bitmap, redraw: () -> Unit) {
    repeat(FIRST_FRAME_MAX_ATTEMPTS) {
        waitForIdle()
        if (!capture().isUniform()) return
        redraw()
        Thread.sleep(FIRST_FRAME_RETRY_DELAY_MS)
    }
}

/** True when every sampled pixel is the colour of the first one: a window background with nothing drawn on it. */
private fun Bitmap.isUniform(): Boolean = captureSamples(this).distinct().size <= 1
