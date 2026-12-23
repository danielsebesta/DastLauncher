package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog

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
