package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog

/**
 * Chooses the icon for one launcher activity.
 *
 * [IconResolveRequest.packs] is highest priority first. A per-app drawable or picked image comes
 * first. Packs come next, and an ordinary pack beats the platform monochrome layer. "App icon"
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
            ?: platformIcon(request)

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
        if (request.choice is PerAppIconChoice.AppIcon) platformIcon(request) else null

    private fun platformIcon(request: IconResolveRequest): ResolvedIcon =
        if (request.themedIcons && request.apiLevel >= MONOCHROME_API && request.platformHasMonochrome) {
            ResolvedIcon.PlatformMonochrome
        } else {
            ResolvedIcon.PlatformIcon
        }
}
