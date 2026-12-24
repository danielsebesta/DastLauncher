package dev.sebesta.dastlauncher.feature.widgets.picker

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Build
import androidx.core.graphics.drawable.toBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class WidgetPreviewLoader @Inject constructor(@ApplicationContext private val context: Context) {
    fun load(selection: ProviderSelection): WidgetPreview = runCatching {
        generated(selection) ?: layout(selection.info) ?: image(selection.info)
    }.getOrDefault(WidgetPreview.None)

    private fun generated(selection: ProviderSelection): WidgetPreview? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return null
        val info = selection.info
        if (info.generatedPreviewCategories and AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN == 0) return null
        val views = AppWidgetManager.getInstance(context)
            .getWidgetPreview(info.provider, selection.profile, AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN)
        return views?.let { WidgetPreview.Live(info, it) }
    }

    private fun layout(info: AppWidgetProviderInfo): WidgetPreview? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || info.previewLayout == 0) return null
        return WidgetPreview.Live(info.clone().apply { initialLayout = info.previewLayout })
    }

    private fun image(info: AppWidgetProviderInfo): WidgetPreview {
        val density = context.resources.displayMetrics.densityDpi
        val drawable = info.loadPreviewImage(context, density) ?: return WidgetPreview.None
        return WidgetPreview.Image(drawable.toBitmap())
    }
}
