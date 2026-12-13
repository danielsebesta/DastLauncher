package dev.sebesta.dastlauncher.feature.widgets.picker

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.UserHandle
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.core.widgets.WidgetInitialHeight
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProfiles
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
internal class AndroidWidgetCatalog @Inject constructor(
    @ApplicationContext private val context: Context,
    private val manager: WidgetManagerGateway,
    private val profiles: WidgetProfiles,
    private val previews: WidgetPreviewLoader,
) : WidgetCatalog {
    private val launcherApps = checkNotNull(context.getSystemService(LauncherApps::class.java))
    private val density get() = context.resources.displayMetrics.density

    override fun groups(safeWindowHeightDp: Int, query: String): List<WidgetProviderGroup> = profiles.hostable()
        .flatMap { profile ->
            manager.getInstalledProvidersForProfile(profile).map { item(it, profile, safeWindowHeightDp) }
        }
        .filter { it.matches(query.trim()) }
        .groupBy { it.selection.info.provider.packageName to it.selection.profile }
        .map { (key, items) ->
            WidgetProviderGroup(
                appLabel = appLabel(items.first().selection.info, key.second),
                packageName = key.first,
                profile = key.second,
                profileKind = profiles.kindOf(key.second),
                providers = items.sortedBy { it.selection.label.lowercase() },
            )
        }
        .sortedBy { it.appLabel.lowercase() }

    override fun preview(selection: ProviderSelection): WidgetPreview = previews.load(selection)

    private fun item(info: AppWidgetProviderInfo, profile: UserHandle, safeWindowHeightDp: Int): WidgetProviderItem {
        val bounds = WidgetHeightBounds.forProvider(
            safeWindowHeightDp = safeWindowHeightDp,
            minResizeHeightDp = info.minResizeHeightOrZero().toDp(),
            maxResizeHeightDp = info.maxResizeHeightOrZero().toDp(),
        )
        val height = WidgetInitialHeight.of(
            targetCellHeight = info.targetCellHeightOrZero(),
            minHeightDp = info.minHeight.toDp(),
            bounds = bounds,
        )
        val label = info.loadLabel(context.packageManager).orEmpty()
        return WidgetProviderItem(ProviderSelection(info, profile, label, height), sizeHint(info))
    }

    private fun sizeHint(info: AppWidgetProviderInfo): WidgetSizeHint {
        val cellWidth = info.targetCellWidthOrZero()
        val cellHeight = info.targetCellHeightOrZero()
        return if (cellWidth > 0 && cellHeight > 0) {
            WidgetSizeHint.Cells(cellWidth, cellHeight)
        } else {
            WidgetSizeHint.Dp(info.minWidth.toDp(), info.minHeight.toDp())
        }
    }

    private fun AppWidgetProviderInfo.targetCellWidthOrZero(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) targetCellWidth else 0

    private fun AppWidgetProviderInfo.targetCellHeightOrZero(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) targetCellHeight else 0

    private fun AppWidgetProviderInfo.minResizeHeightOrZero(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) minResizeHeight else 0

    private fun AppWidgetProviderInfo.maxResizeHeightOrZero(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) maxResizeHeight else 0

    private fun appLabel(info: AppWidgetProviderInfo, profile: UserHandle): String = runCatching {
        launcherApps.getApplicationInfo(
            info.provider.packageName,
            0,
            profile,
        ).loadLabel(context.packageManager).toString()
    }.getOrDefault(info.provider.packageName)

    private fun Int.toDp(): Int = (this / density).roundToInt()

    private fun WidgetProviderItem.matches(query: String): Boolean =
        query.isEmpty() ||
            selection.label.contains(query, ignoreCase = true) ||
            appLabel(selection.info, selection.profile).contains(query, ignoreCase = true)
}
