package dev.sebesta.dastlauncher.feature.widgets.picker

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.os.Build
import android.os.UserHandle
import androidx.core.graphics.drawable.toBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProfiles
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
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
    private val labelCollator by lazy(LazyThreadSafetyMode.NONE) {
        widgetLabelCollator(context.resources.configuration.locales[0])
    }

    override fun groups(safeWindowHeightDp: Int, query: String): List<WidgetProviderGroup> {
        val factsCache = mutableMapOf<Pair<String, UserHandle>, AppFacts>()
        fun facts(packageName: String, profile: UserHandle): AppFacts =
            factsCache.getOrPut(packageName to profile) { loadAppFacts(packageName, profile) }

        // One broken profile or provider must not crash the picker or hide every other widget.
        return runCatching { profiles.hostable() }.getOrDefault(emptyList())
            .flatMap { profile ->
                runCatching { manager.getInstalledProvidersForProfile(profile) }
                    .getOrDefault(emptyList())
                    .mapNotNull { info ->
                        runCatching { item(info, profile, safeWindowHeightDp) }.getOrNull()
                    }
            }
            .filter { item ->
                val packageName = item.selection.info.provider.packageName
                matchesWidgetQuery(
                    query,
                    facts(packageName, item.selection.profile).label,
                    listOf(item.selection.label),
                )
            }
            .groupBy { it.selection.info.provider.packageName to it.selection.profile }
            .map { (key, items) ->
                val app = facts(key.first, key.second)
                WidgetProviderGroup(
                    appLabel = app.label,
                    packageName = key.first,
                    profile = key.second,
                    profileKind = profiles.kindOf(key.second),
                    providers = items.sortedWith(
                        compareBy<WidgetProviderItem> { labelCollator.getCollationKey(it.selection.label) }
                            .thenBy { it.selection.info.provider.flattenToString() },
                    ),
                    icon = app.icon,
                    appCategory = app.category,
                )
            }
            .sortedWith(
                compareBy<WidgetProviderGroup> { labelCollator.getCollationKey(it.appLabel) }
                    .thenBy { it.packageName }
                    .thenBy { profiles.serialOf(it.profile) ?: Long.MIN_VALUE },
            )
    }

    override fun popupGroups(
        owner: PopupWidgetOwner,
        safeWindowHeightDp: Int,
        query: String,
    ): List<WidgetProviderGroup> {
        val all = groups(safeWindowHeightDp, query)
        return when (owner) {
            is PopupWidgetOwner.Folder -> all

            is PopupWidgetOwner.App -> all.filter { group ->
                group.packageName == owner.packageName &&
                    profiles.serialOf(group.profile) == owner.profileSerial
            }
        }
    }

    override fun publishingOwnerKeys(): Set<String> = runCatching { profiles.hostable() }
        .getOrDefault(emptyList())
        .flatMap { profile ->
            runCatching { manager.getInstalledProvidersForProfile(profile) }
                .getOrDefault(emptyList())
                .mapNotNull { info ->
                    runCatching { info.provider.packageName to profile }.getOrNull()
                }
        }
        .mapNotNull { (packageName, profile) ->
            profiles.serialOf(profile)?.let { PopupWidgetOwner.App(packageName, it).key }
        }
        .toSet()

    override fun preview(selection: ProviderSelection): WidgetPreview = previews.load(selection)

    private fun item(info: AppWidgetProviderInfo, profile: UserHandle, safeWindowHeightDp: Int): WidgetProviderItem {
        val height = WidgetResizePolicy.initialHeightDp(info, safeWindowHeightDp, density)
        val label = runCatching { info.loadLabel(context.packageManager) }
            .getOrNull()
            .orEmpty()
            .ifEmpty { info.provider.packageName }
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

    private fun loadAppFacts(packageName: String, profile: UserHandle): AppFacts {
        val info = runCatching { launcherApps.getApplicationInfo(packageName, 0, profile) }.getOrNull()
            ?: return AppFacts(packageName, icon = null, category = null)
        val label = runCatching { info.loadLabel(context.packageManager).toString() }.getOrDefault(packageName)
        val category = info.category.takeUnless { it == ApplicationInfo.CATEGORY_UNDEFINED }
        return AppFacts(label, icon = iconOrNull(info), category = category)
    }

    private fun iconOrNull(info: ApplicationInfo): Bitmap? = runCatching {
        val drawable = info.loadIcon(context.packageManager) ?: return@runCatching null
        val width = drawable.intrinsicWidth
        val height = drawable.intrinsicHeight
        if (width <= 0 || height <= 0) null else drawable.toBitmap(width, height)
    }.getOrNull()

    private fun Int.toDp(): Int = (this / density).roundToInt()
}

private data class AppFacts(val label: String, val icon: Bitmap?, val category: Int?)
