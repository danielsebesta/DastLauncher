package dev.sebesta.dastlauncher.feature.widgets.picker

import android.graphics.Bitmap
import android.os.UserHandle
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection

/** One app's widgets in the picker. A work app is its own group, so the same app in two profiles never mixes. */
internal data class WidgetProviderGroup(
    val appLabel: String,
    val packageName: String,
    val profile: UserHandle,
    val profileKind: WidgetProfileKind,
    val providers: List<WidgetProviderItem>,
    /** Launcher icon for the app row. Null when the package manager has none; the row then draws a letter. */
    val icon: Bitmap? = null,
    /**
     * [android.content.pm.ApplicationInfo.category], or null when the platform has no category
     * ([android.content.pm.ApplicationInfo.CATEGORY_UNDEFINED]). Used only to classify suggestions.
     */
    val appCategory: Int? = null,
)

/** Stable id for expand/collapse. Package alone is not enough: the same app can exist in two profiles. */
internal fun WidgetProviderGroup.pickerGroupKey(): String =
    "$packageName:${profileKind.name}:${profile.hashCode()}"

internal data class WidgetProviderItem(
    val selection: ProviderSelection,
    /** The widget's size in cells, or in dp when the provider does not say, for the card that has no preview. */
    val sizeHint: WidgetSizeHint,
)

internal sealed interface WidgetSizeHint {
    data class Cells(val columns: Int, val rows: Int) : WidgetSizeHint

    data class Dp(val width: Int, val height: Int) : WidgetSizeHint
}
