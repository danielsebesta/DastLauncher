package dev.sebesta.dastlauncher.feature.widgets.resize

import android.appwidget.AppWidgetProviderInfo
import android.os.Build
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightMetrics
import dev.sebesta.dastlauncher.data.widgets.WidgetInitialHeight
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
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

    fun popupBounds(info: AppWidgetProviderInfo, windowHeightDp: Int, density: Float): WidgetHeightBounds {
        val own = bounds(info, windowHeightDp, density)
        val cap = popupMaxHeightDp(windowHeightDp)
        return WidgetHeightBounds(minDp = minOf(own.minDp, cap), maxDp = minOf(own.maxDp, cap))
    }

    fun popupMaxHeightDp(windowHeightDp: Int): Int =
        (windowHeightDp * WidgetHeightMetrics.POPUP_MAX_WINDOW_FRACTION).toInt().coerceAtLeast(1)

    fun sharedBounds(
        placements: List<WidgetPlacement>,
        infoFor: (WidgetPlacement) -> AppWidgetProviderInfo?,
        windowHeightDp: Int,
        density: Float,
    ): WidgetHeightBounds? {
        val infos = placements.mapNotNull(infoFor)
        val (flexible, fixed) = infos.partition(::isVerticallyResizable)
        if (flexible.isEmpty()) return null
        val own = flexible.map { bounds(it, windowHeightDp, density) }
        val lowest = maxOf(
            own.maxOf { it.minDp },
            fixed.maxOfOrNull { initialHeightDp(it, windowHeightDp, density) } ?: 0,
        )
        return WidgetHeightBounds(minDp = lowest, maxDp = maxOf(lowest, own.maxOf { it.maxDp }))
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

internal fun List<WidgetPlacement>.sharingHeightWith(uuid: String): List<WidgetPlacement> {
    val placement = firstOrNull { it.uuid == uuid } ?: return emptyList()
    val stackId = placement.stackId ?: return listOf(placement)
    return filter { it.stackId == stackId }
}
