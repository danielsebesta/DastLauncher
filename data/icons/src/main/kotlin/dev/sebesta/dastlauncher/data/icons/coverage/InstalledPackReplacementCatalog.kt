package dev.sebesta.dastlauncher.data.icons.coverage

import android.content.res.Resources
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.common.IoDispatcher
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.glyphSafeZone
import dev.sebesta.dastlauncher.data.icons.IconMask
import dev.sebesta.dastlauncher.data.icons.IconPackSource
import dev.sebesta.dastlauncher.data.icons.IconRenderer
import dev.sebesta.dastlauncher.data.icons.IconRequest
import dev.sebesta.dastlauncher.data.icons.IconStyle
import dev.sebesta.dastlauncher.data.icons.RenderedIcon
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerCatalog
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerSearch
import dev.sebesta.dastlauncher.data.icons.resolve.GenericIconMatch
import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class InstalledPackReplacementCatalog @Inject constructor(
    private val packSource: IconPackSource,
    private val settings: SettingsRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) : IconReplacementCatalog {
    private val imageSlots = Semaphore(PARALLEL_IMAGES)

    override suspend fun replacementsFor(
        target: IconReplacementTarget,
        listedApps: List<IconReplacementTarget>,
    ): IconReplacements = withContext(dispatcher) {
        val catalogs = offeredCatalogs()
        val labels = packSource.installedIconPacks.value.associate { it.packageName to it.label }
        val packs = catalogs
            .map { it.replacementPack(labels[it.packageName] ?: it.packageName, listedApps) }
            .sortedWith(chosenFirst())
        IconReplacements(
            suggested = suggestionsFor(target, catalogs.associateBy { it.packageName }, packs),
            packs = packs,
        )
    }

    override suspend fun image(
        icon: IconPickerItem.PackDrawable,
        sizePx: Int,
        shape: AppIconShape,
    ): IconReplacementImage? = imageSlots.withPermit {
        withContext(dispatcher) {
            val density = Resources.getSystem().displayMetrics.densityDpi
            packSource.drawable(icon.packPackage, icon.drawableName, density)
                ?.let { drawnSafely(it, icon.themed, sizePx.coerceIn(1, IconRequest.MAX_SIZE_PX), shape) }
                ?.let { IconReplacementImage(it.bitmap, themed = icon.themed) }
        }
    }

    private suspend fun offeredCatalogs(): List<IconPackCatalog> {
        val themedIcons = !settings.appearance.first().originalIcons
        return packSource.discoveredCatalogs.value.filter { pack ->
            pack.installed && pack.drawableNames.isNotEmpty() && (!pack.themed || themedIcons)
        }
    }

    private fun chosenFirst(): Comparator<IconReplacementPack> {
        val chosen = packSource.activeCatalogs.value.map { it.packageName }
        return compareBy(
            { pack -> chosen.indexOf(pack.packageName).takeIf { it >= 0 } ?: chosen.size },
            { pack -> pack.label.lowercase() },
        )
    }
}

private fun IconPackCatalog.replacementPack(
    label: String,
    listedApps: List<IconReplacementTarget>,
): IconReplacementPack {
    val appNames = listedApps.groupBy { mappedDrawable(it) }.mapValues { (_, apps) ->
        apps.flatMap { listOf(it.label, it.systemLabel, it.id.packageName) }.distinct()
    }
    val icons = IconPickerCatalog.packDrawables(packageName, themed, drawableNames.toList()).map { icon ->
        icon.copy(searchTerms = icon.searchTerms + label + appNames[icon.drawableName].orEmpty())
    }
    return IconReplacementPack(packageName, label, icons)
}

private fun IconPackCatalog.mappedDrawable(app: IconReplacementTarget): String? =
    index.drawable(app.id.packageName, app.id.activityName)
        ?: GenericIconMatch.drawable(this, app.id.packageName, app.id.activityName)

private fun suggestionsFor(
    target: IconReplacementTarget,
    catalogs: Map<String, IconPackCatalog>,
    packs: List<IconReplacementPack>,
): List<IconPickerItem.PackDrawable> {
    val mapped = packs.mapNotNull { pack ->
        val drawable = catalogs[pack.packageName]?.mappedDrawable(target)
        pack.icons.firstOrNull { it.drawableName == drawable }
    }
    val alike = if (target.label.count { it.isLetterOrDigit() } < MIN_LABEL_LETTERS) {
        emptyList()
    } else {
        packs.flatMap { pack ->
            IconPickerSearch.search(pack.icons, target.label)
                .filterIsInstance<IconPickerItem.PackDrawable>().take(ALIKE_PER_PACK)
        }
    }
    return (mapped + alike).distinctBy { it.key }.take(MAX_SUGGESTIONS)
}

@Suppress("TooGenericExceptionCaught")
private fun drawnSafely(drawable: Drawable, themed: Boolean, sizePx: Int, shape: AppIconShape): RenderedIcon? = try {
    when {
        themed -> IconRenderer.renderPackGlyph(drawable, sizePx, shape.glyphSafeZone())

        drawable is AdaptiveIconDrawable -> {
            val mask = if (shape == AppIconShape.System) IconMask.System else IconMask.None
            IconRenderer.render(drawable, mask, IconStyle.Colour, sizePx, shape)
        }

        else -> IconRenderer.renderPackArt(drawable, sizePx)
    }
} catch (_: RuntimeException) {
    null
} catch (_: OutOfMemoryError) {
    null
}

private const val PARALLEL_IMAGES = 4
private const val MIN_LABEL_LETTERS = 3
private const val ALIKE_PER_PACK = 8
private const val MAX_SUGGESTIONS = 12
