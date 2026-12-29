package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice

internal data class IconCoverageNotice(
    val app: UncoveredApp,
    val previous: PerAppIconChoice,
    val applied: PerAppIconChoice,
)
