package dev.sebesta.dastlauncher.feature.widgets.host

import android.annotation.SuppressLint
import android.appwidget.AppWidgetHostView
import android.content.Context
import android.view.MotionEvent
import android.view.View

internal class WidgetPreviewHostView(context: Context) : AppWidgetHostView(context) {
    var onFail: () -> Unit = {}

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean = true

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean = false

    override fun getErrorView(): View {
        onFail()
        return View(context)
    }
}
