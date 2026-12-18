/*
 * Copyright (C) 2009 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Changes for DastLauncher: the rounded-corner clip and the size report follow the approach of Launcher3's
 * LauncherAppWidgetHostView; the touch hand-off to home's gesture arbiter replaces its drag-and-drop long-press.
 */
package dev.sebesta.dastlauncher.feature.widgets.host

import android.annotation.SuppressLint
import android.appwidget.AppWidgetHostView
import android.content.Context
import android.graphics.Outline
import android.os.Build
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import androidx.annotation.RequiresApi

/**
 * The widget as home shows it. The platform view is a plain frame layout, so this subclass adds three things
 * (widgets spec rules 18, 30 and 31):
 *
 * - it clips the widget to the system widget corner radius on Android 12 and later;
 * - it reports its size to the provider whenever it changes;
 * - [claimTouch] takes the current touch from the widget's own views once home's gesture arbiter has decided it is a
 *   long-press. The widget's views get a cancel, even when a child asked its parent not to intercept.
 */
internal class DastAppWidgetHostView(context: Context) : AppWidgetHostView(context) {
    private var claimed = false
    private var cancelling = false
    private var lastX = 0f
    private var lastY = 0f

    /** Where the size goes; replaced in tests, which have no provider to tell. */
    internal var sizeReporter: (AppWidgetHostView, Float, Float) -> Unit = WidgetSizeReport::sendSafely

    /** Called on ACTION_DOWN so the multi-widget slot remembers which widget a long-press started on. */
    internal var onTouchDown: (() -> Unit)? = null

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) clipToSystemRadius()
    }

    /** Hands the touch that is down to the host view; the widget's own views receive a cancel. */
    fun claimTouch() {
        if (claimed) return
        claimed = true
        val now = SystemClock.uptimeMillis()
        val cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, lastX, lastY, 0)
        cancelling = true
        try {
            super.dispatchTouchEvent(cancel)
        } finally {
            cancelling = false
            cancel.recycle()
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
            claimed = false
            onTouchDown?.invoke()
        }
        lastX = ev.x
        lastY = ev.y
        return super.dispatchTouchEvent(ev)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean = claimed || super.onInterceptTouchEvent(ev)

    // The view is a gesture sink, not a button: it never reacts to a click of its own.
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!claimed) return super.onTouchEvent(event)
        val finished = event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL
        if (finished && !cancelling) claimed = false
        return true
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        if (width > 0 && height > 0) {
            val density = resources.displayMetrics.density
            sizeReporter(this, width / density, height / density)
        }
        invalidateOutline()
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun clipToSystemRadius() {
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) {
                val radius = view.resources.getDimension(android.R.dimen.system_app_widget_background_radius)
                outline.setRoundRect(0, 0, view.width, view.height, minOf(radius, minOf(view.width, view.height) / 2f))
            }
        }
        clipToOutline = true
    }
}
