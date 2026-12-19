package dev.sebesta.dastlauncher.feature.widgets.picker

import android.graphics.Bitmap
import android.os.UserHandle
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection

internal data class WidgetProviderGroup(
    val appLabel: String,
    val packageName: String,
    val profile: UserHandle,
    val profileKind: WidgetProfileKind,
    val providers: List<WidgetProviderItem>,
    val icon: Bitmap? = null,
    val appCategory: Int? = null,
)

internal fun WidgetProviderGroup.pickerGroupKey(): String =
    "$packageName:${profileKind.name}:${profile.hashCode()}"

internal data class WidgetProviderItem(
    val selection: ProviderSelection,
    val sizeHint: WidgetSizeHint,
)

internal sealed interface WidgetSizeHint {
    data class Cells(val columns: Int, val rows: Int) : WidgetSizeHint

    data class Dp(val width: Int, val height: Int) : WidgetSizeHint
}
