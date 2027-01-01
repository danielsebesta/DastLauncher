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
import android.graphics.Rect
import android.os.Build
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import androidx.annotation.RequiresApi
import androidx.annotation.VisibleForTesting

internal class DastAppWidgetHostView(context: Context) : AppWidgetHostView(context) {
    private var claimed = false
    private var cancelling = false
    private var lastX = 0f
    private var lastY = 0f

    internal var sizeReporter: (AppWidgetHostView, Float, Float) -> Unit = WidgetSizeReport::sendSafely

    internal var onTouchDown: (() -> Unit)? = null

    private var reportPending = false

    @VisibleForTesting
    internal fun reportSizeNow() {
        reportPending = false
        val density = resources.displayMetrics.density
        val removed = if (fillsFrame) systemPadding() else Rect()
        sizeReporter(
            this,
            (width + removed.left + removed.right) / density,
            (height + removed.top + removed.bottom) / density,
        )
    }

    internal var fillsFrame = false
        set(value) {
            field = value
            if (value) super.setPadding(0, 0, 0, 0)
        }

    override fun setPadding(left: Int, top: Int, right: Int, bottom: Int) {
        if (fillsFrame) super.setPadding(0, 0, 0, 0) else super.setPadding(left, top, right, bottom)
    }

    private fun systemPadding(): Rect =
        appWidgetInfo?.provider?.let { getDefaultPaddingForWidget(context, it, null) } ?: Rect()

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) clipToSystemRadius()
    }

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
            if (oldWidth == 0 || oldHeight == 0) {
                reportSizeNow()
            } else if (!reportPending) {
                reportPending = true
                postDelayed(::reportSizeNow, REPORT_EVERY_MILLIS)
            }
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

private const val REPORT_EVERY_MILLIS = 100L
