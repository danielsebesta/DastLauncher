package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.model.ActionChip

internal interface ChipRunner {
    fun run(chip: ActionChip): Boolean
}
