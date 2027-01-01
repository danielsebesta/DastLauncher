package dev.sebesta.dastlauncher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.UserHandle
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession

internal fun sampleWidgetSession(
    context: Context,
    variant: ScreenshotVariant,
    cardBgArgb: Int,
    titleColorArgb: Int,
    subtitleColorArgb: Int,
): WidgetHostSession {
    val info = AppWidgetProviderInfo().apply {
        provider = ComponentName("dev.example", "dev.example.Weather")
        minHeight = 96
    }
    val manager = object : WidgetManagerGateway {
        override fun getInstalledProvidersForProfile(profile: UserHandle) = listOf(info)
        override fun getAppWidgetInfo(appWidgetId: Int) = info
        override fun bindAppWidgetIdIfAllowed(
            appWidgetId: Int,
            profile: UserHandle,
            provider: ComponentName,
            options: Bundle?,
        ) = true
    }
    return widgetSession(
        FakeWidgetHostGateway { sampleHostView(context, variant, cardBgArgb, titleColorArgb, subtitleColorArgb) },
        manager,
    )
}

private fun sampleHostView(
    context: Context,
    variant: ScreenshotVariant,
    cardBgArgb: Int,
    titleColorArgb: Int,
    subtitleColorArgb: Int,
): DastAppWidgetHostView {
    val density = context.resources.displayMetrics.density
    val padPx = (16 * density).toInt()
    val isRtl = variant.layoutDirection == LayoutDirection.Rtl
    val container = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutDirection = if (isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        setPadding(padPx, padPx, padPx, padPx)
        background = GradientDrawable().apply {
            setColor(cardBgArgb)
            cornerRadius = 16 * density
        }
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        addView(
            TextView(context).apply {
                text = "Prague 18°"
                setTextColor(titleColorArgb)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, 20f * density * variant.fontScale)
            },
        )
        addView(
            TextView(context).apply {
                text = "Partly cloudy · Feels like 17°"
                setTextColor(subtitleColorArgb)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, 14f * density * variant.fontScale)
            },
        )
    }
    return DastAppWidgetHostView(context).apply {
        sizeReporter = { _, _, _ -> }
        addView(container)
    }
}
