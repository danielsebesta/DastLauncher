package dev.sebesta.dastlauncher.core.ui.input

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** What the activity adds: gamepad A as a click, the stick as the D-pad, and the launcher keys nobody else took. */
@RunWith(RobolectricTestRunner::class)
class LauncherInputBridgeTest {
    private val host = LauncherKeyHost()
    private val injected = mutableListOf<KeyEvent>()
    private var backWanted = true
    private var backs = 0
    private var now = 0L
    private val bridge = LauncherInputBridge(
        keys = host,
        goBack = {
            if (backWanted) backs++
            backWanted
        },
        inject = { injected += it },
        clock = { now },
    )

    private fun key(code: Int, action: Int = KeyEvent.ACTION_DOWN, repeat: Int = 0) =
        KeyEvent(0L, 0L, action, code, repeat)

    private fun stick(x: Float, y: Float, hatX: Float = 0f, hatY: Float = 0f): MotionEvent {
        val properties = arrayOf(MotionEvent.PointerProperties().apply { id = 0 })
        val coords = arrayOf(
            MotionEvent.PointerCoords().apply {
                setAxisValue(MotionEvent.AXIS_X, x)
                setAxisValue(MotionEvent.AXIS_Y, y)
                setAxisValue(MotionEvent.AXIS_HAT_X, hatX)
                setAxisValue(MotionEvent.AXIS_HAT_Y, hatY)
            },
        )
        return MotionEvent.obtain(
            0L, 0L, MotionEvent.ACTION_MOVE, 1, properties, coords, 0, 0, 1f, 1f, 0, 0,
            InputDevice.SOURCE_JOYSTICK, 0,
        )
    }

    @Test
    fun gamepadABecomesTheDpadCentreKeyKeepingItsPhase() {
        val down = bridge.translate(key(KeyEvent.KEYCODE_BUTTON_A))
        val up = bridge.translate(key(KeyEvent.KEYCODE_BUTTON_A, KeyEvent.ACTION_UP))

        assertEquals(KeyEvent.KEYCODE_DPAD_CENTER, down.keyCode)
        assertEquals(KeyEvent.ACTION_DOWN, down.action)
        assertEquals(KeyEvent.KEYCODE_DPAD_CENTER, up.keyCode)
        assertEquals(KeyEvent.ACTION_UP, up.action)
    }

    @Test
    fun otherKeysPassThroughUnchanged() {
        val tab = key(KeyEvent.KEYCODE_TAB)
        assertEquals(tab, bridge.translate(tab))
    }

    @Test
    fun theLeftStickIsInjectedAsADpadPress() {
        assertTrue(bridge.onGenericMotion(stick(x = 0f, y = 0.9f)))

        assertEquals(
            listOf(
                KeyEvent.KEYCODE_DPAD_DOWN to KeyEvent.ACTION_DOWN,
                KeyEvent.KEYCODE_DPAD_DOWN to KeyEvent.ACTION_UP,
            ),
            injected.map { it.keyCode to it.action },
        )
    }

    @Test
    fun theHatWinsOverTheStickWhenBothMove() {
        bridge.onGenericMotion(stick(x = 0.9f, y = 0f, hatX = 0f, hatY = -1f))

        assertEquals(KeyEvent.KEYCODE_DPAD_UP, injected.first().keyCode)
    }

    @Test
    fun aStickInTheDeadZoneInjectsNothingAndAMotionThatIsNotAJoystickIsLeftAlone() {
        assertTrue(bridge.onGenericMotion(stick(x = 0.1f, y = 0.1f)))
        assertTrue(injected.isEmpty())

        val mouse = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_HOVER_MOVE, 5f, 5f, 0)
        assertFalse(bridge.onGenericMotion(mouse))
    }

    @Test
    fun aLauncherKeyNobodyTookGoesToTheNewestHandlerThatWantsIt() {
        val seen = mutableListOf<String>()
        host.register {
            seen += "home $it"
            true
        }
        host.register {
            seen += "search $it"
            it == LauncherKeyAction.Search
        }

        assertTrue(bridge.onKeyDown(key(KeyEvent.KEYCODE_BUTTON_START)))
        assertTrue(bridge.onKeyDown(key(KeyEvent.KEYCODE_BUTTON_Y)))

        assertEquals(
            listOf("search HomeMenu", "home HomeMenu", "search Search"),
            seen,
        )
    }

    @Test
    fun aRepeatedKeyAndAnUnmappedKeyAreNotForwarded() {
        host.register { true }

        assertFalse(bridge.onKeyDown(key(KeyEvent.KEYCODE_BUTTON_START, repeat = 1)))
        assertFalse(bridge.onKeyDown(key(KeyEvent.KEYCODE_A)))
        assertFalse(
            "Escape is a Back press on key up, not a key for the surface",
            bridge.onKeyDown(key(KeyEvent.KEYCODE_ESCAPE)),
        )
    }

    @Test
    fun escapeAndGamepadBPressBackOnKeyUpWhenSomethingWantsIt() {
        assertTrue(bridge.onKeyUp(key(KeyEvent.KEYCODE_ESCAPE, KeyEvent.ACTION_UP)))
        assertTrue(bridge.onKeyUp(key(KeyEvent.KEYCODE_BUTTON_B, KeyEvent.ACTION_UP)))
        assertEquals(2, backs)

        backWanted = false
        assertFalse(
            "at rest on home Back does nothing, so neither does Escape",
            bridge.onKeyUp(key(KeyEvent.KEYCODE_ESCAPE, KeyEvent.ACTION_UP)),
        )
        assertFalse(bridge.onKeyUp(key(KeyEvent.KEYCODE_BUTTON_START, KeyEvent.ACTION_UP)))
    }

    @Test
    fun aRemovedHandlerNoLongerAnswers() {
        val remove = host.register { true }
        assertTrue(host.dispatch(LauncherKeyAction.Search))

        remove()

        assertFalse(host.dispatch(LauncherKeyAction.Search))
    }
}
