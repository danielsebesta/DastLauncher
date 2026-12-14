package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * What the host can do for the entry. An action the host cannot do is left out of the sheet, never shown dead; every
 * default is "can", so a host that wires everything states nothing.
 *
 * @property folders the host keeps folders, so the Folder action and its picker are offered.
 * @property pinShortcuts the host can pin a shortcut to favourites, so each shortcut row has its pin button.
 * @property changeIcon the host has an icon picker, so the sheet offers Change icon and the edit
 * page icon can be tapped.
 */
@Immutable
data class SheetCapabilities(
    val folders: Boolean = true,
    val pinShortcuts: Boolean = true,
    val changeIcon: Boolean = true,
)
