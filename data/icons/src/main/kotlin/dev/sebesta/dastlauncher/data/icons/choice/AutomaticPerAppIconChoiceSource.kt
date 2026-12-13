package dev.sebesta.dastlauncher.data.icons.choice

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice

internal object AutomaticPerAppIconChoiceSource : PerAppIconChoiceSource {
    override fun storedChoice(id: AppEntryId): PerAppIconChoice = PerAppIconChoice.Automatic
}
