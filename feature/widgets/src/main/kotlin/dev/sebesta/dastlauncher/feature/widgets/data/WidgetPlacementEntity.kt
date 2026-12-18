package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface

@Entity(tableName = "widget_placements")
internal data class WidgetPlacementEntity(
    @PrimaryKey val uuid: String,
    val appWidgetId: Int?,
    val providerPackage: String,
    val providerClass: String,
    val profileKind: String,
    val profileSerial: Long?,
    val surface: String,
    val heightDp: Int,
    val savedLabel: String,
    val isPendingConfig: Boolean,
    @ColumnInfo(defaultValue = "0") val fullWidth: Boolean = false,
    @ColumnInfo(defaultValue = "0") val sortOrder: Int = 0,
    @ColumnInfo(defaultValue = "0") val fillsScreen: Boolean = false,
    @ColumnInfo(defaultValue = "0") val replacesClock: Boolean = false,
    val stackId: String? = null,
    @ColumnInfo(defaultValue = "0") val stackOrder: Int = 0,
    val hostAppKey: String? = null,
)

internal fun WidgetPlacementEntity.toPlacement(): WidgetPlacement = WidgetPlacement(
    uuid = uuid,
    appWidgetId = appWidgetId,
    provider = WidgetProviderIdentity(providerPackage, providerClass),
    // Fail closed: only the two kinds this module writes are trusted. A stored "private" or unknown
    // kind (corrupt row, restore, future format) maps to PrivateSpace so it is never hosted or labelled
    // as personal; the view model removes such rows on cold start.
    profileKind = when (profileKind) {
        PROFILE_PERSONAL -> WidgetProfileKind.Personal
        PROFILE_WORK -> WidgetProfileKind.Work
        else -> WidgetProfileKind.PrivateSpace
    },
    profileSerial = profileSerial,
    surface = surface.toSurface(),
    heightDp = heightDp,
    savedLabel = savedLabel,
    isPendingConfig = isPendingConfig,
    fullWidth = fullWidth,
    sortOrder = sortOrder,
    fillsScreen = fillsScreen,
    replacesClock = replacesClock,
    stackId = stackId,
    stackOrder = stackOrder,
    hostAppKey = hostAppKey,
)

/** Private Space is never saved (spec rule 29); callers never hand such a placement to the store. */
internal fun WidgetPlacement.toEntity(): WidgetPlacementEntity {
    require(profileKind != WidgetProfileKind.PrivateSpace)
    return WidgetPlacementEntity(
        uuid = uuid,
        appWidgetId = appWidgetId,
        providerPackage = provider.packageName,
        providerClass = provider.className,
        profileKind = if (profileKind == WidgetProfileKind.Work) PROFILE_WORK else PROFILE_PERSONAL,
        profileSerial = profileSerial,
        surface = surface.stored(),
        heightDp = heightDp,
        savedLabel = savedLabel,
        isPendingConfig = isPendingConfig,
        fullWidth = fullWidth,
        sortOrder = sortOrder,
        fillsScreen = fillsScreen,
        replacesClock = replacesClock,
        stackId = stackId,
        stackOrder = stackOrder,
        hostAppKey = hostAppKey,
    )
}

internal fun WidgetSurface.stored(): String = when (this) {
    WidgetSurface.HomeInline -> SURFACE_HOME_INLINE
    WidgetSurface.WidgetPage -> SURFACE_WIDGET_PAGE
    WidgetSurface.AppSheet -> SURFACE_ROW_POPUP
}

internal fun String.toSurface(): WidgetSurface = when (this) {
    SURFACE_WIDGET_PAGE -> WidgetSurface.WidgetPage
    SURFACE_ROW_POPUP -> WidgetSurface.AppSheet
    else -> WidgetSurface.HomeInline
}

private const val PROFILE_PERSONAL = "personal"
private const val PROFILE_WORK = "work"
private const val SURFACE_HOME_INLINE = "home_inline"
private const val SURFACE_WIDGET_PAGE = "widget_page"
private const val SURFACE_ROW_POPUP = "row_popup"
