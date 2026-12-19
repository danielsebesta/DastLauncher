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
import dev.sebesta.dastlauncher.core.designsystem.shape.glyphSafeZoneFraction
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
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

private const val KIND_CACHE_ENTRIES = 1024
private const val FALLBACK_DENSITY_DPI = 320

/**
 * Turns an icon request into a bitmap. Everything here blocks, so callers run it off the main thread. This is the one
 * place an icon source is chosen: an in-use icon pack's drawable when [IconResolver] picks one and it loads, then
 * the platform's own icon. A pack drawable that cannot be loaded falls through to the next pack, then the platform.
 */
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
    private var materialSymbolsDefault = false

    @Volatile
    private var unknownAppIconFallback = UnknownAppIconFallback.Default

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
                append(tweaks.deriveGlyph)
                append(tweaks.contrastPercent)
                append(tweaks.invert)
            }
            if (materialSymbolsDefault) {
                append(":symbols=1:")
                append(unknownAppIconFallback.name)
            }
        }
        return IconDiskCacheKey.of(
            request = request,
            packageLastUpdateTime = platform.packageLastUpdateTime(request.id),
            packRevision = effectivePack,
        )
    }

    fun render(request: IconRequest): RenderedIcon? {
        val stored = choiceSource.storedChoice(request.id)
        val choice = Choice(request.id, themed = request.style == IconStyle.Monochrome, stored = stored)
        val excludedPacks = mutableSetOf<String>()
        var rendered: RenderedIcon? = null
        var settled = false
        while (!settled) {
            when (val step = choice.renderStep(excludedPacks, request)) {
                is RenderStep.Done -> {
                    rendered = step.icon
                    settled = true
                }

                is RenderStep.Retry -> excludedPacks += step.packPackage
            }
        }
        val tweaked = rendered?.let { recoloured(it, stored.conversion) }
        tweaked?.let { kinds.put(kindCacheKey(request.id, request.style), it.kind) }
        return tweaked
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

                is KindStep.Retry -> excludedPacks += step.packPackage
            }
        }
        kind?.let { kinds.put(key, it) }
        return kind
    }

    /** The badge alone, cropped from where the system drew it on a transparent square. Null when it draws none. */
    @Synchronized
    fun profileBadge(profileSerial: Long): Bitmap? = badges.getOrPut(profileSerial) { drawBadge(profileSerial) }

    /**
     * One entry's icon choice changed: forget only its remembered kind, so the next draw resolves the new
     * choice. The disk cache needs no eviction, its key already carries the choice.
     */
    fun forgetEntry(id: AppEntryId) {
        kinds.snapshot().keys.filter { it.isKeyOfEntry(id) }.forEach(kinds::remove)
    }

    fun forgetPackage(packageName: String) {
        platform.forgetPackage(packageName)
        kinds.snapshot().keys.filter { it.isKeyOfPackage(packageName) }.forEach(kinds::remove)
        diskCache?.evictPackage(packageName)
    }

    fun setMaterialSymbolsDefault(enabled: Boolean) {
        if (materialSymbolsDefault == enabled) return
        materialSymbolsDefault = enabled
        forgetAllKinds()
    }

    fun setTweaks(next: IconTweaks) {
        if (tweaks == next) return
        tweaks = next
        forgetAllKinds()
    }

    private fun recoloured(icon: RenderedIcon, conversion: IconConversion): RenderedIcon = when {
        !IconTweakRenderer.changesColour(tweaks, conversion) -> icon

        icon.kind == AppIconKind.Adaptive || icon.kind == AppIconKind.Legacy || icon.kind == AppIconKind.PackArt ->
            RenderedIcon(IconTweakRenderer.recolour(icon.bitmap, tweaks, conversion), icon.kind)

        else -> icon
    }

    private fun extractionOptions(conversion: IconConversion, shape: AppIconShape): GlyphExtractionOptions =
        GlyphExtractionOptions.from(
            conversion = conversion,
            contrastPercent = IconTweakRenderer.resolvedContrastPercent(tweaks, conversion),
            safeZoneFraction = shape.glyphSafeZoneFraction(),
        )

    private fun derivedGlyph(
        source: RenderedIcon,
        conversion: IconConversion,
        shape: AppIconShape,
    ): RenderedIcon = RenderedIcon(
        IconTweakRenderer.glyphOf(source.bitmap, extractionOptions(conversion, shape)),
        AppIconKind.Monochrome,
    )

    /**
     * Derived glyph for a platform icon, from the source the conversion names: the adaptive foreground
     * alone when it is a separated logo, otherwise the composed icon through legacy extraction. A
     * named source that cannot produce a glyph falls through to the next one rather than failing.
     */
    private fun derivedPlatformGlyph(
        drawable: Drawable,
        sizePx: Int,
        conversion: IconConversion,
        shape: AppIconShape,
    ): RenderedIcon? {
        val options = extractionOptions(conversion, shape)
        if (conversion.source != IconConversionSource.ComposedIcon) {
            IconRenderer.renderForeground(drawable, sizePx)?.let { foreground ->
                IconTweakRenderer.glyphFromForeground(foreground, options)?.let { glyph ->
                    return RenderedIcon(glyph, AppIconKind.Monochrome)
                }
            }
        }
        return IconRenderer.render(drawable, IconMask.None, IconStyle.Colour, sizePx)
            ?.let { derivedGlyph(it, conversion, shape) }
    }

    /**
     * The category fallback glyph for [id], in the same bundled style and plate as a chosen symbol.
     * Null only when no glyph typefaces are bound, in which case the caller keeps its old answer.
     */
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

    private fun categoryFallbackKind(id: AppEntryId): AppIconKind {
        val category = platform.applicationCategory(id).takeIf { it >= 0 }
        return when (CategoryFallbackGlyph.forCategory(category, packageName = id.packageName)) {
            is CategoryFallbackGlyph.Symbol -> AppIconKind.Symbol
            CategoryFallbackGlyph.NeutralRing -> AppIconKind.Monogram
        }
    }

    fun setUnknownAppIconFallback(fallback: UnknownAppIconFallback) {
        if (unknownAppIconFallback == fallback) return
        unknownAppIconFallback = fallback
        forgetAllKinds()
    }

    fun forgetProfile(profileSerial: Long) {
        kinds.snapshot().keys.filter { it.isKeyOfProfile(profileSerial) }.forEach(kinds::remove)
        synchronized(badges) { badges.remove(profileSerial) }
        diskCache?.evictProfile(profileSerial)
    }

    /** Forgets every remembered kind, after the pack order, a pack's contents, or the themed switch changed. */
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
            val glyph = IconRenderer.renderPackGlyph(drawable, request.sizePx)
            RenderedIcon(
                IconTweakRenderer.resizeGlyph(
                    glyph.bitmap,
                    conversion,
                    request.appIconShape.glyphSafeZoneFraction(),
                ),
                glyph.kind,
            )
        }

        drawable is AdaptiveIconDrawable ->
            IconRenderer.render(drawable, request.mask, IconStyle.Colour, request.sizePx, request.appIconShape)

        else -> IconRenderer.renderPackArt(drawable, request.sizePx).let {
            val derive = tweaks.deriveGlyph ||
                (conversion.makesGlyph && conversion != IconConversion.NEUTRAL)
            if (request.style == IconStyle.Monochrome && derive) {
                derivedGlyph(it, conversion, request.appIconShape)
            } else {
                it
            }
        }
    }

    /**
     * Draws a pack's drawable, or null when drawing it fails: a pack's vector or bitmap can be broken or too large
     * to draw, and that must fall through to the next source instead of taking the launcher down.
     */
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
        themed && tweaks.deriveGlyph -> AppIconKind.Monochrome
        else -> AppIconKind.PackArt
    }

    private sealed interface RenderStep {
        data class Done(val icon: RenderedIcon?) : RenderStep

        data class Retry(val packPackage: String) : RenderStep
    }

    private sealed interface KindStep {
        data class Done(val kind: AppIconKind?) : KindStep

        data class Retry(val packPackage: String) : KindStep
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

    /** Resolves one entry against the packs in use, loading the platform icon only when the answer needs it. */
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
    ) {
        private var platformIcon: Drawable? = null
        private var platformLoaded = false
        private var hasMonochrome: Boolean? = null

        fun platformDrawable(): Drawable? {
            if (!platformLoaded) {
                platformIcon = platform.loadIcon(id)
                platformLoaded = true
            }
            return platformIcon
        }

        fun resolve(excluded: Set<String>): ResolvedIcon {
            val packs = (packSource?.activeCatalogs?.value ?: emptyList()).filter { it.packageName !in excluded }
            val resolved = resolveWith(packs, platformHasMonochrome = hasMonochrome ?: false)
            if (!themed || resolved !is ResolvedIcon.PlatformIcon || hasMonochrome != null) return resolved
            // A monochrome answer needs the platform icon's layer; check it once, then resolve again.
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

        /**
         * The platform icon under the global tweaks and this icon's conversion. A converted app icon
         * names its glyph source; extraction that produces nothing readable falls back to the category
         * glyph instead of a blank or a solid block. The fallback only replaces a glyph that failed: a
         * colour icon the person asked for is never swapped, and an entry absent from the profile has
         * no icon at all.
         */
        @Suppress("CyclomaticComplexMethod")
        private fun renderPlatform(request: IconRequest, monochromeLayer: Boolean): RenderedIcon? {
            val conversion = stored.conversion
            val converted = stored is PerAppIconChoice.ConvertedAppIcon
            val drawable = platformDrawable()
            // No drawable means no such entry in this profile: the row must not invent a glyph for it.
            // The category fallback replaces only a glyph this icon's own extraction failed to produce.
            if (drawable == null) return null
            val wantsGlyph = themed && conversion.source != IconConversionSource.ColourIcon &&
                (tweaks.deriveGlyph || converted)
            if (!wantsGlyph) {
                return if (monochromeLayer && conversion.source == IconConversionSource.Automatic) {
                    IconRenderer.render(drawable, request.mask, IconStyle.Monochrome, request.sizePx)
                        ?.let { glyph ->
                            RenderedIcon(
                                IconTweakRenderer.resizeGlyph(
                                    glyph.bitmap,
                                    conversion,
                                    request.appIconShape.glyphSafeZoneFraction(),
                                ),
                                glyph.kind,
                            )
                        }
                } else {
                    IconRenderer.render(drawable, request.mask, IconStyle.Colour, request.sizePx)
                }
            }
            val glyph = when (conversion.source) {
                IconConversionSource.MonochromeLayer, IconConversionSource.Automatic ->
                    if (monochromeLayer) {
                        IconRenderer.render(drawable, request.mask, IconStyle.Monochrome, request.sizePx)
                            ?.let { layer ->
                                RenderedIcon(
                                    IconTweakRenderer.resizeGlyph(
                                        layer.bitmap,
                                        conversion,
                                        request.appIconShape.glyphSafeZoneFraction(),
                                    ),
                                    layer.kind,
                                )
                            }
                    } else {
                        derivedPlatformGlyph(drawable, request.sizePx, conversion, request.appIconShape)
                    }

                IconConversionSource.AdaptiveForeground,
                IconConversionSource.ComposedIcon,
                -> derivedPlatformGlyph(drawable, request.sizePx, conversion, request.appIconShape)

                IconConversionSource.ColourIcon -> null
            }
            return glyph?.takeIf { IconTweakRenderer.glyphIsUsable(it.bitmap) }
                ?: categoryFallback(id, request)
                ?: glyph
        }

        private fun packRenderStep(resolved: ResolvedIcon.PackDrawable, request: IconRequest): RenderStep {
            val drawable = packDrawable(resolved) ?: return RenderStep.Retry(resolved.packPackage)
            val rendered = renderPackSafely(drawable, resolved, request, stored.conversion)
            return if (rendered != null) RenderStep.Done(rendered) else RenderStep.Retry(resolved.packPackage)
        }

        fun kindStep(excludedPacks: Set<String>): KindStep =
            when (val resolved = resolve(excludedPacks)) {
                is ResolvedIcon.BundledSymbol -> KindStep.Done(AppIconKind.Symbol)

                is ResolvedIcon.BundledMonogram -> KindStep.Done(AppIconKind.Monogram)

                is ResolvedIcon.PackDrawable -> {
                    val drawable = packDrawable(resolved)
                    if (drawable == null) {
                        KindStep.Retry(resolved.packPackage)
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
            val converted = stored is PerAppIconChoice.ConvertedAppIcon
            val wantsGlyph = themed && conversion.source != IconConversionSource.ColourIcon &&
                (tweaks.deriveGlyph || converted)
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
                choice = stored,
                themedIcons = themed,
                apiLevel = Build.VERSION.SDK_INT,
                platformHasMonochrome = platformHasMonochrome,
                packs = packs,
                dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
                applicationCategory = if (materialSymbolsDefault) {
                    platform.applicationCategory(id).takeIf {
                        it >= 0
                    }
                } else {
                    null
                },
                materialSymbolsDefault = materialSymbolsDefault,
                intentSymbol = if (materialSymbolsDefault) platform.symbolForIntents(id) else null,
                unknownAppIconFallback = unknownAppIconFallback,
                unknownAppMonogram = if (materialSymbolsDefault) {
                    platform.monogramForLauncherActivity(id)
                } else {
                    "?"
                },
            ),
        )
    }
}
