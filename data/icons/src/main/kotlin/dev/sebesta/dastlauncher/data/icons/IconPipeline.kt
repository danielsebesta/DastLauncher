package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.core.graphics.createBitmap
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.glyphSafeZone
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.AutomaticPerAppIconChoiceSource
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceSource
import dev.sebesta.dastlauncher.data.icons.conversion.CategoryFallbackGlyph
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversionSource
import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import dev.sebesta.dastlauncher.data.icons.resolve.IconResolveRequest
import dev.sebesta.dastlauncher.data.icons.resolve.IconResolver
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.resolve.ResolvedIcon
import dev.sebesta.dastlauncher.data.icons.resolve.toPerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

private const val KIND_CACHE_ENTRIES = 1024
private const val FALLBACK_DENSITY_DPI = 320
private val SOURCES_WITH_OWN_SYMBOL = setOf(IconConversionSource.Automatic, IconConversionSource.MonochromeLayer)

@Singleton
@Suppress("TooManyFunctions")
internal class IconPipeline @Inject constructor(
    private val platform: IconPlatform,
    private val packSource: IconPackSource? = null,
    private val choiceSource: PerAppIconChoiceSource = AutomaticPerAppIconChoiceSource,
    private val glyphTypefaces: BundledGlyphTypefaces? = null,
    private val diskCache: IconDiskCache? = null,
    private val privateProfileGuard: PrivateProfileGuard = PrivateProfileGuard(platform),
) {
    @Volatile
    private var tweaks = IconTweaks()
    private val kinds = LruCache<String, AppIconKind>(KIND_CACHE_ENTRIES)
    private val badges = HashMap<Long, Bitmap?>()

    fun setPrivateProfileSerial(serial: Long?) {
        privateProfileGuard.setSerial(serial)
        if (serial != null) {
            diskCache?.evictProfile(serial)
        }
    }

    fun isPrivateProfile(profileSerial: Long): Boolean = privateProfileGuard.isPrivate(profileSerial)

    fun cachedKindOf(id: AppEntryId, style: IconStyle): AppIconKind? = kinds.get(kindCacheKey(id, style))

    fun rememberKind(id: AppEntryId, style: IconStyle, kind: AppIconKind) {
        kinds.put(kindCacheKey(id, style), kind)
    }

    fun diskCacheKey(request: IconRequest): IconDiskCacheKey {
        val packPart = packSource?.activePackRevision()
            ?.takeUnless {
                it == IconPlatform.PLATFORM_PACK_REVISION &&
                    platform.packRevision() != IconPlatform.PLATFORM_PACK_REVISION
            }
            ?: platform.packRevision()
        val stored = choiceSource.storedChoice(request.id)
        val effectivePack = buildString {
            append(packPart)
            if (stored != PerAppIconChoice.Automatic) {
                append(":choice=")
                append(stored)
            }
            if (!tweaks.isNeutral) {
                append(":tweaks=")
                append(tweaks.contrastPercent)
                append(tweaks.invert)
            }
        }
        return IconDiskCacheKey.of(
            request = request,
            packageLastUpdateTime = platform.packageLastUpdateTime(request.id),
            packRevision = effectivePack,
        )
    }

    fun render(request: IconRequest): RenderedIcon? {
        val icon = render(request, choiceSource.storedChoice(request.id)) { platform.loadIcon(request.id) }
        icon?.let { kinds.put(kindCacheKey(request.id, request.style), it.kind) }
        return icon
    }

    fun adjust(id: AppEntryId): IconAdjustment {
        val icon by lazy { platform.loadIcon(id) }
        return IconAdjustment { request, conversion ->
            render(request, conversion.toPerAppIconChoice()) { icon?.apply { setBounds(0, 0, 0, 0) } }
        }
    }

    private fun render(request: IconRequest, stored: PerAppIconChoice, loadIcon: () -> Drawable?): RenderedIcon? {
        val choice = Choice(request.id, themed = request.style == IconStyle.Monochrome, stored, loadIcon)
        val excludedPacks = mutableSetOf<String>()
        var rendered: RenderedIcon? = null
        var settled = false
        while (!settled) {
            when (val step = choice.renderStep(excludedPacks, request)) {
                is RenderStep.Done -> {
                    rendered = step.icon
                    settled = true
                }

                is RenderStep.Retry -> step.packPackage?.let(excludedPacks::add)
            }
        }
        return rendered
            ?.let { recoloured(it, stored.conversion, request.appIconShape) }
            ?.scaledTo(request.sizePx)
    }

    fun kindOf(
        id: AppEntryId,
        style: IconStyle,
        sizePx: Int = platform.defaultSizePx,
        shape: AppIconShape = AppIconShape.System,
    ): AppIconKind? {
        val key = kindCacheKey(id, style)
        kinds.get(key)?.let { return it }
        if (diskCache != null && !isPrivateProfile(id.profileSerial)) {
            val mask = if (shape == AppIconShape.System) IconMask.System else IconMask.None
            val diskKind = diskCache.readKind(
                diskCacheKey(IconRequest(id, mask, style, sizePx, appIconShape = shape)),
            )
            if (diskKind != null) {
                kinds.put(key, diskKind)
                return diskKind
            }
        }
        val themed = style == IconStyle.Monochrome
        val stored = choiceSource.storedChoice(id)
        val choice = Choice(id, themed, stored)
        val excludedPacks = mutableSetOf<String>()
        var kind: AppIconKind? = null
        var settled = false
        while (!settled) {
            when (val step = choice.kindStep(excludedPacks)) {
                is KindStep.Done -> {
                    kind = step.kind
                    settled = true
                }

                is KindStep.Retry -> step.packPackage?.let(excludedPacks::add)
            }
        }
        kind?.let { kinds.put(key, it) }
        return kind
    }

    @Synchronized
    fun profileBadge(profileSerial: Long): Bitmap? = badges.getOrPut(profileSerial) { drawBadge(profileSerial) }

    fun forgetEntry(id: AppEntryId) {
        kinds.snapshot().keys.filter { it.isKeyOfEntry(id) }.forEach(kinds::remove)
    }

    fun forgetPackage(packageName: String) {
        platform.forgetPackage(packageName)
        kinds.snapshot().keys.filter { it.isKeyOfPackage(packageName) }.forEach(kinds::remove)
        diskCache?.evictPackage(packageName)
    }

    fun setTweaks(next: IconTweaks) {
        if (tweaks == next) return
        tweaks = next
        forgetAllKinds()
    }

    private fun recoloured(
        icon: RenderedIcon,
        conversion: IconConversion,
        shape: AppIconShape,
    ): RenderedIcon = when {
        icon.kind == AppIconKind.Monochrome && (conversion.invert xor tweaks.invert) ->
            RenderedIcon(IconTweakRenderer.invertGlyph(icon.bitmap, conversion, shape.glyphSafeZone()), icon.kind)

        !IconTweakRenderer.changesColour(tweaks, conversion) -> icon

        icon.kind == AppIconKind.Adaptive || icon.kind == AppIconKind.Legacy || icon.kind == AppIconKind.PackArt ->
            RenderedIcon(IconTweakRenderer.recolour(icon.bitmap, tweaks, conversion), icon.kind)

        else -> icon
    }

    private fun extractionOptions(conversion: IconConversion, shape: AppIconShape): GlyphExtractionOptions =
        GlyphExtractionOptions.from(
            conversion = conversion,
            contrastPercent = IconTweakRenderer.resolvedContrastPercent(tweaks, conversion),
            safeZone = shape.glyphSafeZone(),
        )

    private fun derivedGlyph(
        source: RenderedIcon,
        conversion: IconConversion,
        shape: AppIconShape,
    ): RenderedIcon = RenderedIcon(
        IconTweakRenderer.glyphOf(source.bitmap, extractionOptions(conversion, shape)),
        AppIconKind.Monochrome,
    )

    private fun foregroundGlyph(drawable: Drawable, options: GlyphExtractionOptions): Bitmap? {
        val visible = IconRenderer.renderForeground(drawable, GLYPH_SOURCE_SIZE)
            ?.let { IconTweakRenderer.glyphFromForeground(it, options) } ?: return null
        val whole = IconRenderer.renderForegroundLayer(drawable, GLYPH_SOURCE_SIZE)
            ?.let { IconTweakRenderer.glyphFromForeground(it, options) }
        return whole ?: visible
    }

    private fun derivedPlatformGlyph(
        drawable: Drawable,
        conversion: IconConversion,
        shape: AppIconShape,
    ): RenderedIcon? {
        val options = extractionOptions(conversion, shape)
        if (conversion.source != IconConversionSource.ComposedIcon) {
            foregroundGlyph(drawable, options)?.let { return RenderedIcon(it, AppIconKind.Monochrome) }
            IconRenderer.renderForegroundLayer(drawable, GLYPH_SOURCE_SIZE)
                ?.let { layer -> IconTweakRenderer.glyphFromPlatedForeground(layer, options) }
                ?.let { glyph -> return RenderedIcon(glyph, AppIconKind.Monochrome) }
        }
        return IconRenderer.render(drawable, IconMask.None, IconStyle.Colour, GLYPH_SOURCE_SIZE)
            ?.let { derivedGlyph(it, conversion, shape) }
    }

    private fun monochromeGlyph(
        drawable: Drawable,
        sizePx: Int,
        conversion: IconConversion,
        shape: AppIconShape,
    ): RenderedIcon? = IconRenderer.renderMonochrome(drawable, sizePx, shape.glyphSafeZone())?.let { layer ->
        RenderedIcon(IconTweakRenderer.resizeGlyph(layer.bitmap, conversion, shape.glyphSafeZone()), layer.kind)
    }

    private fun tonalGlyph(drawable: Drawable, shape: AppIconShape): RenderedIcon? =
        IconRenderer.render(drawable, IconMask.None, IconStyle.Colour, GLYPH_SOURCE_SIZE)
            ?.let { IconTweakRenderer.tonalGlyphOf(it.bitmap, shape.glyphSafeZone()) }
            ?.let { RenderedIcon(it, AppIconKind.Monochrome) }

    private fun categoryFallback(id: AppEntryId, request: IconRequest): RenderedIcon? {
        val faces = glyphTypefaces ?: return null
        val category = platform.applicationCategory(id).takeIf { it >= 0 }
        val tint = request.glyphTintPalette.colorFor(IconGlyphTintRole.Primary)
        return when (val fallback = CategoryFallbackGlyph.forCategory(category, packageName = id.packageName)) {
            is CategoryFallbackGlyph.Symbol -> MaterialSymbolCatalog.codepointOf(fallback.symbolName)
                ?.let { codepoint ->
                    BundledGlyphRenderer.renderBundledSymbol(
                        faces.materialSymbols,
                        codepoint,
                        tint,
                        request.sizePx,
                    )
                }

            CategoryFallbackGlyph.NeutralRing -> BundledGlyphRenderer.renderBundledMonogram(
                faces.monogram,
                text = "",
                tintArgb = tint,
                sizePx = request.sizePx,
                ring = true,
            )
        }
    }

    fun forgetProfile(profileSerial: Long) {
        kinds.snapshot().keys.filter { it.isKeyOfProfile(profileSerial) }.forEach(kinds::remove)
        synchronized(badges) { badges.remove(profileSerial) }
        diskCache?.evictProfile(profileSerial)
    }

    fun forgetAllKinds() {
        kinds.evictAll()
    }

    private fun packDrawable(resolved: ResolvedIcon.PackDrawable): Drawable? {
        val source = packSource ?: return null
        val density = platform.densityDpi.takeIf { it > 0 } ?: FALLBACK_DENSITY_DPI
        return source.drawable(resolved.packPackage, resolved.drawableName, density)
    }

    private fun renderPack(
        drawable: Drawable,
        resolved: ResolvedIcon.PackDrawable,
        request: IconRequest,
        conversion: IconConversion,
    ): RenderedIcon? = when {
        resolved.themed && request.style == IconStyle.Monochrome -> {
            val glyph = IconRenderer.renderPackGlyph(
                drawable,
                GLYPH_SOURCE_SIZE,
                request.appIconShape.glyphSafeZone(),
            )
            RenderedIcon(
                IconTweakRenderer.resizeGlyph(
                    glyph.bitmap,
                    conversion,
                    request.appIconShape.glyphSafeZone(),
                ),
                glyph.kind,
            )
        }

        drawable is AdaptiveIconDrawable ->
            IconRenderer.render(drawable, request.mask, IconStyle.Colour, request.sizePx, request.appIconShape)

        conversion.makesGlyph && conversion != IconConversion.NEUTRAL ->
            derivedGlyph(
                IconRenderer.renderPackArt(drawable, GLYPH_SOURCE_SIZE),
                conversion,
                request.appIconShape,
            )

        else -> IconRenderer.renderPackArt(drawable, request.sizePx)
    }

    @Suppress("TooGenericExceptionCaught")
    private fun renderPackSafely(
        drawable: Drawable,
        resolved: ResolvedIcon.PackDrawable,
        request: IconRequest,
        conversion: IconConversion,
    ): RenderedIcon? = try {
        renderPack(drawable, resolved, request, conversion)
    } catch (_: RuntimeException) {
        null
    } catch (_: OutOfMemoryError) {
        null
    }

    private fun packKind(drawable: Drawable, resolved: ResolvedIcon.PackDrawable, themed: Boolean): AppIconKind = when {
        resolved.themed && themed -> AppIconKind.Monochrome
        drawable is AdaptiveIconDrawable -> AppIconKind.Adaptive
        else -> AppIconKind.PackArt
    }

    private sealed interface RenderStep {
        data class Done(val icon: RenderedIcon?) : RenderStep

        data class Retry(val packPackage: String?) : RenderStep
    }

    private sealed interface KindStep {
        data class Done(val kind: AppIconKind?) : KindStep

        data class Retry(val packPackage: String?) : KindStep
    }

    private fun drawBadge(profileSerial: Long): Bitmap? {
        val size = platform.defaultSizePx
        val bounds = Rect()
        val badged = platform.badgeOnBlank(profileSerial, size, bounds) ?: return null
        val area = Rect(0, 0, size, size).takeIf { it.intersect(bounds) } ?: return null
        val canvasBitmap = createBitmap(size, size)
        badged.setBounds(0, 0, size, size)
        badged.draw(Canvas(canvasBitmap))
        return Bitmap.createBitmap(canvasBitmap, area.left, area.top, area.width(), area.height())
    }

    private fun renderBundled(
        resolved: ResolvedIcon,
        request: IconRequest,
        storedConversion: IconConversion,
    ): RenderedIcon? {
        val faces = glyphTypefaces ?: return null
        val tint = request.glyphTintPalette.colorFor(
            when (resolved) {
                is ResolvedIcon.BundledSymbol -> resolved.tintRole
                is ResolvedIcon.BundledMonogram -> resolved.tintRole
                else -> return null
            },
        )
        return when (resolved) {
            is ResolvedIcon.BundledSymbol ->
                BundledGlyphRenderer.renderBundledSymbol(
                    faces.materialSymbols,
                    resolved.codepoint,
                    tint,
                    request.sizePx,
                    glyphScalePercent = storedConversion.glyphScalePercent,
                )

            is ResolvedIcon.BundledMonogram ->
                BundledGlyphRenderer.renderBundledMonogram(
                    faces.monogram,
                    resolved.text,
                    tint,
                    request.sizePx,
                    ring = resolved.ring,
                    glyphScalePercent = storedConversion.glyphScalePercent,
                )

            else -> null
        }
    }

    private inner class Choice(
        private val id: AppEntryId,
        private val themed: Boolean,
        private val stored: PerAppIconChoice,
        private val loadIcon: () -> Drawable? = { platform.loadIcon(id) },
    ) {
        private var platformIcon: Drawable? = null
        private var platformLoaded = false
        private var hasMonochrome: Boolean? = null
        private var ownDrawableFailed = false

        fun platformDrawable(): Drawable? {
            if (!platformLoaded) {
                platformIcon = loadIcon()
                platformLoaded = true
            }
            return platformIcon
        }

        fun resolve(excluded: Set<String>): ResolvedIcon {
            val packs = (packSource?.activeCatalogs?.value ?: emptyList()).filter { it.packageName !in excluded }
            val resolved = resolveWith(packs, platformHasMonochrome = hasMonochrome ?: false)
            if (!themed || resolved !is ResolvedIcon.PlatformIcon || hasMonochrome != null) return resolved
            hasMonochrome = platformDrawable()?.let { IconRenderer.kindOf(it, IconStyle.Monochrome) != null } ?: false
            return if (hasMonochrome == true) resolveWith(packs, platformHasMonochrome = true) else resolved
        }

        fun renderStep(excludedPacks: Set<String>, request: IconRequest): RenderStep =
            when (val resolved = resolve(excludedPacks)) {
                is ResolvedIcon.BundledSymbol, is ResolvedIcon.BundledMonogram ->
                    RenderStep.Done(renderBundled(resolved, request, stored.conversion))

                is ResolvedIcon.PackDrawable -> packRenderStep(resolved, request)

                ResolvedIcon.PlatformMonochrome -> RenderStep.Done(renderPlatform(request, monochromeLayer = true))

                else -> RenderStep.Done(renderPlatform(request, monochromeLayer = false))
            }

        @Suppress("CyclomaticComplexMethod")
        private fun renderPlatform(request: IconRequest, monochromeLayer: Boolean): RenderedIcon? {
            val conversion = stored.conversion
            val drawable = platformDrawable()
            if (drawable == null) return null
            val wantsGlyph = themed && conversion.source != IconConversionSource.ColourIcon
            if (!wantsGlyph) {
                return if (monochromeLayer && conversion.source == IconConversionSource.Automatic) {
                    monochromeGlyph(drawable, GLYPH_SOURCE_SIZE, conversion, request.appIconShape)
                } else {
                    IconRenderer.render(drawable, request.mask, IconStyle.Colour, request.sizePx, request.appIconShape)
                }
            }
            val ownSymbol = monochromeLayer && conversion.source in SOURCES_WITH_OWN_SYMBOL
            val glyph = if (ownSymbol) {
                monochromeGlyph(drawable, GLYPH_SOURCE_SIZE, conversion, request.appIconShape)
            } else {
                derivedPlatformGlyph(drawable, conversion, request.appIconShape)
            }
            return glyph?.takeIf { IconTweakRenderer.glyphIsUsable(it.bitmap) }
                ?: tonalGlyph(drawable, request.appIconShape)
                ?: categoryFallback(id, request)
                ?: glyph
        }

        private fun packRenderStep(resolved: ResolvedIcon.PackDrawable, request: IconRequest): RenderStep {
            val drawable = packDrawable(resolved) ?: return RenderStep.Retry(packToExclude(resolved))
            val rendered = renderPackSafely(drawable, resolved, request, stored.conversion)
            return if (rendered != null) RenderStep.Done(rendered) else RenderStep.Retry(packToExclude(resolved))
        }

        private fun packToExclude(failed: ResolvedIcon.PackDrawable): String? {
            val own = stored as? PerAppIconChoice.PackDrawable
            val ownFailedFirst = !ownDrawableFailed &&
                own?.packPackage == failed.packPackage &&
                own?.drawableName == failed.drawableName
            if (ownFailedFirst) ownDrawableFailed = true
            return failed.packPackage.takeUnless { ownFailedFirst }
        }

        fun kindStep(excludedPacks: Set<String>): KindStep =
            when (val resolved = resolve(excludedPacks)) {
                is ResolvedIcon.BundledSymbol -> KindStep.Done(AppIconKind.Symbol)

                is ResolvedIcon.BundledMonogram -> KindStep.Done(AppIconKind.Monogram)

                is ResolvedIcon.PackDrawable -> {
                    val drawable = packDrawable(resolved)
                    if (drawable == null) {
                        KindStep.Retry(packToExclude(resolved))
                    } else {
                        KindStep.Done(packKind(drawable, resolved, themed))
                    }
                }

                ResolvedIcon.PlatformMonochrome -> KindStep.Done(
                    if (stored.conversion.source == IconConversionSource.ColourIcon) {
                        platformKind()
                    } else {
                        platformDrawable()?.let { IconRenderer.kindOf(it, IconStyle.Monochrome) }
                    },
                )

                else -> KindStep.Done(platformKind())
            }

        private fun platformKind(): AppIconKind? {
            val drawable = platformDrawable() ?: return null
            val conversion = stored.conversion
            val wantsGlyph = themed && conversion.source != IconConversionSource.ColourIcon
            return if (wantsGlyph) {
                AppIconKind.Monochrome
            } else {
                IconRenderer.kindOf(drawable, IconStyle.Colour)
            }
        }

        private fun resolveWith(
            packs: List<IconPackCatalog>,
            platformHasMonochrome: Boolean,
        ): ResolvedIcon = IconResolver.resolve(
            IconResolveRequest(
                packageName = id.packageName,
                className = id.activityName,
                choice = if (ownDrawableFailed) PerAppIconChoice.Automatic else stored,
                themedIcons = themed,
                apiLevel = Build.VERSION.SDK_INT,
                platformHasMonochrome = platformHasMonochrome,
                packs = packs,
                dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
            ),
        )
    }
}
