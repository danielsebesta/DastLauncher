package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion

internal fun interface IconAdjustment {
    suspend fun render(request: IconRequest, conversion: IconConversion): RenderedIcon?
}
