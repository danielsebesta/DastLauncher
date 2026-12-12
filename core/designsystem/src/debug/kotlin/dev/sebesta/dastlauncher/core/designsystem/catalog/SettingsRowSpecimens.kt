package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewConditions

@Composable
internal fun SettingsSwitchRowSpecimen() {
    OnSurface {
        SettingsSwitchRow(title = "Show notification previews", checked = true, onCheckedChange = {})
        SettingsSwitchRow(
            title = "Suggested apps",
            summary = "Show often used apps when search is empty",
            checked = false,
            onCheckedChange = {},
        )
        SettingsSwitchRow(
            title = "Work apps",
            summary = "Needs DastLauncher as the home app",
            checked = true,
            onCheckedChange = {},
            enabled = false,
        )
    }
}

@Composable
internal fun SettingsNavigationRowSpecimen() {
    OnSurface {
        SettingsNavigationRow(title = "Hidden apps", onClick = {})
        SettingsNavigationRow(title = "Backup", summary = "Export or import a file", onClick = {})
    }
}

@Composable
internal fun SettingsValueRowSpecimen() {
    OnSurface {
        SettingsValueRow(title = "Icon shape", value = "Circle", onClick = {})
        SettingsValueRow(title = "Theme", value = "Follow the system", onClick = {})
    }
}

@PreviewConditions
@Composable
private fun SettingsSwitchRowPreview() {
    SpecimenPreview { SettingsSwitchRowSpecimen() }
}

@PreviewConditions
@Composable
private fun SettingsNavigationRowPreview() {
    SpecimenPreview { SettingsNavigationRowSpecimen() }
}

@PreviewConditions
@Composable
private fun SettingsValueRowPreview() {
    SpecimenPreview { SettingsValueRowSpecimen() }
}
