package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Outline
import android.os.Bundle
import android.os.SystemClock
import android.util.SizeF
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetSizeReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DastAppWidgetHostViewTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    private class RecordingChild(context: Context) : View(context) {
        val actions = mutableListOf<Int>()

        override fun onTouchEvent(event: MotionEvent): Boolean {
            actions += event.actionMasked
            return true
        }
    }

    private fun hostWithChild(): Pair<DastAppWidgetHostView, RecordingChild> {
        val host = DastAppWidgetHostView(context)
        val child = RecordingChild(context)
        host.addView(
            child,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
        )
        host.measure(
            View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.EXACTLY),
        )
        host.layout(0, 0, 400, 200)
        return host to child
    }

    private fun send(host: View, action: Int, x: Float = 50f, y: Float = 50f, downTime: Long = DOWN_TIME): Boolean {
        val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, y, 0)
        return host.dispatchTouchEvent(event).also { event.recycle() }
    }

    @Test
    fun `the widget's own views see the touch until it is claimed`() {
        val (host, child) = hostWithChild()

        send(host, MotionEvent.ACTION_DOWN)
        send(host, MotionEvent.ACTION_MOVE, y = 60f)

        assertEquals(listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE), child.actions)
    }

    @Test
    fun `claiming the touch cancels the widget's views and keeps the rest of the touch from them`() {
        val (host, child) = hostWithChild()
        send(host, MotionEvent.ACTION_DOWN)

        host.claimTouch()
        val moved = send(host, MotionEvent.ACTION_MOVE, y = 80f)
        send(host, MotionEvent.ACTION_UP, y = 80f)

        assertEquals(listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_CANCEL), child.actions)
        assertTrue(moved)
    }

    @Test
    fun `a child that asks its parent not to intercept cannot keep a claimed touch`() {
        val (host, child) = hostWithChild()
        send(host, MotionEvent.ACTION_DOWN)
        host.requestDisallowInterceptTouchEvent(true)

        host.claimTouch()
        send(host, MotionEvent.ACTION_MOVE, y = 80f)

        assertEquals(listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_CANCEL), child.actions)
    }

    @Test
    fun `the next touch after a claim goes to the widget again`() {
        val (host, child) = hostWithChild()
        send(host, MotionEvent.ACTION_DOWN)
        host.claimTouch()
        send(host, MotionEvent.ACTION_UP)

        send(host, MotionEvent.ACTION_DOWN, downTime = DOWN_TIME + 1000)

        assertEquals(MotionEvent.ACTION_DOWN, child.actions.last())
    }

    @Test
    fun `a widget that fills its frame has no padding of its own`() {
        val host = DastAppWidgetHostView(context)
        host.setPadding(8, 8, 8, 8)

        host.fillsFrame = true
        assertEquals(listOf(0, 0, 0, 0), host.paddings())
        host.setPadding(8, 8, 8, 8)
        assertEquals(listOf(0, 0, 0, 0), host.paddings())
    }

    private fun View.paddings() = listOf(paddingLeft, paddingTop, paddingRight, paddingBottom)

    @Test
    fun `on android 12 and later it clips to the system widget radius`() {
        val (host, _) = hostWithChild()
        val outline = Outline()

        host.outlineProvider.getOutline(host, outline)

        assertTrue(host.clipToOutline)
        assertTrue(outline.radius > 0f)
        assertEquals(1, listOf(outline.radius).distinct().size)
    }

    @Test
    @Config(sdk = [30])
    fun `before android 12 it does not clip`() {
        val (host, _) = hostWithChild()

        assertFalse(host.clipToOutline)
    }

    @Test
    fun `it reports its first size at once and later ones only now and then`() {
        val reports = mutableListOf<Pair<Float, Float>>()
        val host = DastAppWidgetHostView(context).also { it.sizeReporter = { _, w, h -> reports += w to h } }

        host.layout(0, 0, 400, 200)
        assertEquals(listOf(400f to 200f), reports)

        (210..300 step 10).forEach { host.layout(0, 0, 400, it) }
        assertEquals(listOf(400f to 200f), reports)

        host.reportSizeNow()
        assertEquals(listOf(400f to 200f, 400f to 300f), reports)
    }

    @Test
    fun `from android 12 the provider gets the size list and the bounds`() {
        val view = RecordingView(context)

        WidgetSizeReport.send(view, 360f, 120f)

        assertEquals(listOf(SizeF(360f, 120f)), view.sizes)
        val options = checkNotNull(view.options)
        assertEquals(360, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH))
        assertEquals(360, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH))
        assertEquals(120, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT))
        assertEquals(120, options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT))
    }

    @Test
    @Config(sdk = [30])
    fun `before android 12 the provider gets the four bounds`() {
        val view = RecordingView(context)

        WidgetSizeReport.send(view, 360f, 120f)

        assertEquals(listOf(360, 120, 360, 120), view.bounds)
    }

    private class RecordingView(context: Context) : AppWidgetHostView(context) {
        var sizes: List<SizeF>? = null
        var options: Bundle? = null
        var bounds: List<Int>? = null

        override fun updateAppWidgetSize(newOptions: Bundle, sizes: MutableList<SizeF>) {
            this.options = newOptions
            this.sizes = sizes
        }

        @Deprecated("Deprecated in Java")
        override fun updateAppWidgetSize(
            newOptions: Bundle,
            minWidth: Int,
            minHeight: Int,
            maxWidth: Int,
            maxHeight: Int,
        ) {
            bounds = listOf(minWidth, minHeight, maxWidth, maxHeight)
        }
    }

    private companion object {
        const val DOWN_TIME = 1000L
    }
}
