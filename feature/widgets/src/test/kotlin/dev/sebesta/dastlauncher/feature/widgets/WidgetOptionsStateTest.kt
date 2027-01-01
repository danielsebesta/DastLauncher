package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WidgetOptionsStateTest {
    private val configure = ComponentName("dev.example", "dev.example.Configure")

    @Test
    fun `settings and reconfigure appear only when configure activity is declared`() {
        val withConfigure = providerInfo(configure = configure)
        val withoutConfigure = providerInfo(configure = null)
        val widget = placement(uuid = "w1")

        val present = WidgetOptionsState.from(widget, listOf(widget), withConfigure)
        val absent = WidgetOptionsState.from(widget, listOf(widget), withoutConfigure)
        val nullInfo = WidgetOptionsState.from(widget, listOf(widget), null)

        assertTrue(present.canOpenSettings)
        assertTrue(present.canReconfigure)
        assertFalse(absent.canOpenSettings)
        assertFalse(absent.canReconfigure)
        assertFalse(nullInfo.canOpenSettings)
        assertFalse(nullInfo.canReconfigure)
    }

    @Test
    fun `move is hidden when there is only one home widget`() {
        val only = placement(uuid = "only")

        val options = WidgetOptionsState.from(only, listOf(only), providerInfo())

        assertFalse(options.canMove)
        assertFalse(options.canMoveUp)
        assertFalse(options.canMoveDown)
    }

    @Test
    fun `move up and down reflect position among multiple home widgets`() {
        val first = placement(uuid = "first")
        val middle = placement(uuid = "middle")
        val last = placement(uuid = "last")
        val all = listOf(first, middle, last)

        val firstState = WidgetOptionsState.from(first, all, providerInfo())
        val middleState = WidgetOptionsState.from(middle, all, providerInfo())
        val lastState = WidgetOptionsState.from(last, all, providerInfo())

        assertTrue(firstState.canMove)
        assertFalse(firstState.canMoveUp)
        assertTrue(firstState.canMoveDown)

        assertTrue(middleState.canMove)
        assertTrue(middleState.canMoveUp)
        assertTrue(middleState.canMoveDown)

        assertTrue(lastState.canMove)
        assertTrue(lastState.canMoveUp)
        assertFalse(lastState.canMoveDown)
    }

    @Test
    fun `fullWidth and resize capabilities reflect placement and provider`() {
        val widget = placement(uuid = "w1").copy(fullWidth = true, fillsScreen = true, savedLabel = "Agenda")
        val resizable = providerInfo(resizeMode = AppWidgetProviderInfo.RESIZE_VERTICAL)

        val options = WidgetOptionsState.from(widget, listOf(widget), resizable)

        assertEquals("Agenda", options.label)
        assertTrue(options.fullWidth)
        assertTrue(options.fillsScreen)
        assertFalse(options.canResize)
        val inColumn = widget.copy(fillsScreen = false)
        assertTrue(WidgetOptionsState.from(inColumn, listOf(inColumn), resizable).canResize)
    }

    @Test
    fun `a widget outside a stack can start one unless it covers the clock or the screen`() {
        val lone = placement(uuid = "lone")
        val partner = placement(uuid = "partner")
        val stacked = placement(uuid = "stacked").copy(stackId = "s", stackOrder = 0)

        val asClock = placement(uuid = "clock").copy(replacesClock = true)

        assertTrue(WidgetOptionsState.from(lone, listOf(lone), providerInfo()).canAddToStack)
        assertFalse(WidgetOptionsState.from(asClock, listOf(asClock), providerInfo()).canAddToStack)
        assertTrue(WidgetOptionsState.from(lone, listOf(lone, partner), providerInfo()).canAddToStack)
        assertTrue(WidgetOptionsState.from(lone, listOf(lone, stacked), providerInfo()).canAddToStack)
        assertFalse(WidgetOptionsState.from(stacked, listOf(stacked, partner), providerInfo()).canAddToStack)
    }

    @Test
    fun `full width is offered only where it changes the width`() {
        val inColumn = placement(uuid = "column")
        val asClock = placement(uuid = "clock").copy(replacesClock = true)
        val inPopup = placement(uuid = "popup").copy(hostAppKey = "dev.example")

        assertTrue(WidgetOptionsState.from(inColumn, listOf(inColumn), providerInfo()).offersFullWidth)
        assertFalse(WidgetOptionsState.from(asClock, listOf(asClock), providerInfo()).offersFullWidth)
        assertFalse(WidgetOptionsState.from(inPopup, listOf(inPopup), providerInfo()).offersFullWidth)
    }

    @Test
    fun `a popup widget can be resized when its provider allows it`() {
        val inPopup = placement(uuid = "popup").copy(hostAppKey = "dev.example")
        val resizable = providerInfo().apply { resizeMode = AppWidgetProviderInfo.RESIZE_VERTICAL }
        val fixed = providerInfo().apply { resizeMode = AppWidgetProviderInfo.RESIZE_NONE }

        assertTrue(WidgetOptionsState.from(inPopup, listOf(inPopup), resizable).canResize)
        assertFalse(WidgetOptionsState.from(inPopup, listOf(inPopup), fixed).canResize)
    }

    @Test
    fun `remove from stack appears only for a stacked widget`() {
        val stacked = placement(uuid = "stacked").copy(stackId = "s", stackOrder = 1)
        val plain = placement(uuid = "plain")

        val inStack = WidgetOptionsState.from(stacked, listOf(stacked, plain), providerInfo())
        val alone = WidgetOptionsState.from(plain, listOf(stacked, plain), providerInfo())

        assertTrue(inStack.inStack)
        assertTrue(inStack.canRemoveFromStack)
        assertFalse(alone.inStack)
        assertFalse(alone.canRemoveFromStack)
    }
}
