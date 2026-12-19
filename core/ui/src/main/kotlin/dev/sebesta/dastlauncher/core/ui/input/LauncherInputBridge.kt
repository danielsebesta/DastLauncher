package dev.sebesta.dastlauncher.core.ui.input

import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity

class LauncherInputBridge(
    private val keys: LauncherKeyHost,
    private val goBack: () -> Boolean,
    private val inject: (KeyEvent) -> Unit,
    private val clock: () -> Long,
) {
    private val stick = StickDirectionKeys()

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

    fun onKeyDown(event: KeyEvent): Boolean {
        if (event.repeatCount != 0) return false
        val action = LauncherKeyMap.actionFor(event)
        return action != null && action != LauncherKeyAction.Dismiss && keys.dispatch(action)
    }

    fun onKeyUp(event: KeyEvent): Boolean =
        LauncherKeyMap.actionFor(event) == LauncherKeyAction.Dismiss && goBack()
}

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
