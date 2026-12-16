package dev.sebesta.dastlauncher.core.ui.input

import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity

/**
 * What an activity adds to Compose's own key handling so the whole launcher runs from a keyboard, a remote or a
 * gamepad (accessibility-input spec, rules 3 to 5). The activity calls the four functions from its own overrides.
 *
 * @param keys the window's [LauncherKeyHost], which gets the launcher keys nobody else took.
 * @param goBack runs what the system Back button would, and returns whether anything wanted it; the home activity
 *   answers false at rest, where Back does nothing, so Escape does not close the launcher.
 * @param inject delivers a synthesised key to the window, through the same path as a real one.
 */
class LauncherInputBridge(
    private val keys: LauncherKeyHost,
    private val goBack: () -> Boolean,
    private val inject: (KeyEvent) -> Unit,
    private val clock: () -> Long,
) {
    private val stick = StickDirectionKeys()

    /** Compose does not take the gamepad's A as a click, so it arrives as the D-pad's centre key, which it does. */
    fun translate(event: KeyEvent): KeyEvent {
        if (event.keyCode != KeyEvent.KEYCODE_BUTTON_A) return event
        return KeyEvent(
            event.downTime,
            event.eventTime,
            event.action,
            KeyEvent.KEYCODE_DPAD_CENTER,
            event.repeatCount,
            event.metaState,
            event.deviceId,
            event.scanCode,
            event.flags,
            event.source,
        )
    }

    /** A joystick's stick or hat as the D-pad presses focus search listens to; true when [event] was one. */
    fun onGenericMotion(event: MotionEvent): Boolean {
        val isStick = event.source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK &&
            event.actionMasked == MotionEvent.ACTION_MOVE
        if (!isStick) return false
        val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
        val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
        val hatActive = hatX != 0f || hatY != 0f
        val x = if (hatActive) hatX else event.getAxisValue(MotionEvent.AXIS_X)
        val y = if (hatActive) hatY else event.getAxisValue(MotionEvent.AXIS_Y)
        stick.update(x, y, clock()).forEach { code ->
            inject(KeyEvent(KeyEvent.ACTION_DOWN, code))
            inject(KeyEvent(KeyEvent.ACTION_UP, code))
        }
        return true
    }

    /** A launcher key no focused element took goes to the surface that is showing; true when one answered. */
    fun onKeyDown(event: KeyEvent): Boolean {
        if (event.repeatCount != 0) return false
        val action = LauncherKeyMap.actionFor(event)
        return action != null && action != LauncherKeyAction.Dismiss && keys.dispatch(action)
    }

    /** A dismiss key no focused element took is a Back press; true when something took it. */
    fun onKeyUp(event: KeyEvent): Boolean =
        LauncherKeyMap.actionFor(event) == LauncherKeyAction.Dismiss && goBack()
}

/**
 * The bridge for this activity: [keys] for the surfaces, Back through the activity's own dispatcher, and synthesised
 * keys through the window's callback, the entry point a real key press takes into the view hierarchy. With
 * [closesAtRoot] Escape also closes the activity when nothing else wants Back, as the Back button does for settings;
 * home leaves it false so Escape never closes home.
 */
fun ComponentActivity.launcherInputBridge(keys: LauncherKeyHost, closesAtRoot: Boolean): LauncherInputBridge =
    LauncherInputBridge(
        keys = keys,
        goBack = {
            val wanted = closesAtRoot || onBackPressedDispatcher.hasEnabledCallbacks()
            if (wanted) onBackPressedDispatcher.onBackPressed()
            wanted
        },
        inject = { window.callback?.dispatchKeyEvent(it) },
        clock = SystemClock::uptimeMillis,
    )
