package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback

/**
 * Chooses the icon for one launcher activity.
 *
 * [IconResolveRequest.packs] is highest priority first. A per-app drawable or picked image comes
 * first. Packs come next, then the optional global bundled-symbol default, then the platform icon
 * or its monochrome layer. "App icon"
 * skips packs and still uses that layer when the switch is on. A themed pack is skipped while the
 * switch is off. No monochrome glyph is invented, and pack background, mask and overlay layers
 * are not a source.
 */
internal object IconResolver {
    const val CALENDAR_DAY_COUNT = 31
    const val MONOCHROME_API = 33

    fun resolve(request: IconResolveRequest): ResolvedIcon =
        chosenDrawable(request)
            ?: forcedPlatform(request)
            ?: SpecificIconLookup.find(request)
            ?: globalSymbol(request)
            ?: platformIcon(request)

    /**
     * A curated catalog mapping after packs. An app it does not cover gets a label monogram or a ring, or, for
     * [UnknownAppIconFallback.AppIcon], nothing here so that [platformIcon] shows the app's own icon.
     */
    private fun globalSymbol(request: IconResolveRequest): ResolvedIcon? {
        if (!request.materialSymbolsDefault || request.choice !is PerAppIconChoice.Automatic) return null
        val symbol = dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCategoryDefaults.symbolFor(
            request.applicationCategory,
            request.intentSymbol,
            request.packageName,
        )
        val glyph = symbol?.let { name ->
            MaterialSymbolCatalog.codepointOf(name)?.let { codepoint ->
                ResolvedIcon.BundledSymbol(
                    name,
                    codepoint,
                    dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole.Primary,
                )
            }
        }
        val tint = dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole.Primary
        return glyph ?: when (request.unknownAppIconFallback) {
            UnknownAppIconFallback.AppIcon -> null

            UnknownAppIconFallback.Ring ->
                ResolvedIcon.BundledMonogram(text = "", tintRole = tint, ring = true)

            UnknownAppIconFallback.Monogram ->
                ResolvedIcon.BundledMonogram(request.unknownAppMonogram, tint)
        }
    }

    private fun chosenDrawable(request: IconResolveRequest): ResolvedIcon? {
        val choice = request.choice
        return when {
            choice is PerAppIconChoice.PackDrawable && choice.loads && packChoiceAllowed(choice, request) ->
                ResolvedIcon.PackDrawable(choice.packPackage, choice.drawableName, themed = choice.themed)

            choice is PerAppIconChoice.PickedImage && choice.loads -> ResolvedIcon.PickedImage

            choice is PerAppIconChoice.BundledSymbol -> {
                val codepoint = MaterialSymbolCatalog.codepointOf(choice.symbolName) ?: return null
                ResolvedIcon.BundledSymbol(choice.symbolName, codepoint, choice.tintRole)
            }

            choice is PerAppIconChoice.Monogram -> {
                val text = choice.text.normalizedMonogram() ?: return null
                ResolvedIcon.BundledMonogram(text, choice.tintRole)
            }

            else -> null
        }
    }

    private fun packChoiceAllowed(choice: PerAppIconChoice.PackDrawable, request: IconResolveRequest): Boolean =
        !choice.themed || request.themedIcons

    private fun forcedPlatform(request: IconResolveRequest): ResolvedIcon? =
        if (request.choice is PerAppIconChoice.AppIcon ||
            request.choice is PerAppIconChoice.ConvertedAppIcon
        ) {
            platformIcon(request)
        } else {
            null
        }

    private fun platformIcon(request: IconResolveRequest): ResolvedIcon =
        if (request.themedIcons && request.apiLevel >= MONOCHROME_API && request.platformHasMonochrome) {
            ResolvedIcon.PlatformMonochrome
        } else {
            ResolvedIcon.PlatformIcon
        }
}
