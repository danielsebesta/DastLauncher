package dev.sebesta.dastlauncher.feature.widgets.resize

import android.appwidget.AppWidgetProviderInfo
import android.os.Build
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.data.widgets.WidgetInitialHeight
import kotlin.math.roundToInt

internal object WidgetResizePolicy {
    fun isVerticallyResizable(info: AppWidgetProviderInfo?): Boolean =
        info != null && (info.resizeMode and AppWidgetProviderInfo.RESIZE_VERTICAL) != 0

    fun bounds(info: AppWidgetProviderInfo, windowHeightDp: Int, density: Float): WidgetHeightBounds {
        require(density > 0f)
        return WidgetHeightBounds.forProvider(
            safeWindowHeightDp = windowHeightDp,
            minResizeHeightDp = info.minResizeHeightOrZero().toDp(density),
            maxResizeHeightDp = info.maxResizeHeightOrZero().toDp(density),
        )
    }

    fun initialHeightDp(info: AppWidgetProviderInfo, windowHeightDp: Int, density: Float): Int {
        val bounds = bounds(info, windowHeightDp, density)
        val targetCellHeight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) info.targetCellHeight else 0
        return WidgetInitialHeight.of(
            targetCellHeight = targetCellHeight,
            minHeightDp = info.minHeight.toDp(density),
            bounds = bounds,
        )
    }

    private fun AppWidgetProviderInfo.minResizeHeightOrZero(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) minResizeHeight else 0

    private fun AppWidgetProviderInfo.maxResizeHeightOrZero(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) maxResizeHeight else 0

    private fun Int.toDp(density: Float): Int = (this / density).roundToInt()
}
