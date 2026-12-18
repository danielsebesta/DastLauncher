package dev.sebesta.dastlauncher.feature.widgets.host

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import kotlin.math.roundToInt

/** The size options a provider is told about (widgets spec rule 16). The sizes are the view's full size in dp. */
internal object WidgetSizeReport {
    fun options(widthDp: Float, heightDp: Float): Bundle = Bundle().apply {
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp.roundToInt())
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp.roundToInt())
        putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp.roundToInt())
        putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp.roundToInt())
    }

    fun send(view: AppWidgetHostView, widthDp: Float, heightDp: Float) {
        if (!widthDp.isFinite() || !heightDp.isFinite()) return
        val options = options(widthDp, heightDp)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            view.updateAppWidgetSize(options, listOf(SizeF(widthDp, heightDp)))
        } else {
            val width = widthDp.roundToInt()
            val height = heightDp.roundToInt()
            @Suppress("DEPRECATION")
            view.updateAppWidgetSize(options, width, height, width, height)
        }
    }

    /** [send] from layout: a provider that died between bind and layout must not crash home. */
    fun sendSafely(view: AppWidgetHostView, widthDp: Float, heightDp: Float) {
        runCatching { send(view, widthDp, heightDp) }
    }
}
