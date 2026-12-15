package dev.sebesta.dastlauncher.feature.home.dastbutton

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction

/**
 * The Dast Button as home draws it: the actions it runs after the device had its say, the torch, the app an
 * "open app" or shortcut action names, and what the chooser offers.
 *
 * @param tap the tap action; a stored action this device cannot run has already become Search.
 * @param swipeUp the swipe-up action; one this device cannot run has become [DastButtonAction.Nothing].
 * @param tapApp the installed app [tap] opens or runs a shortcut of, for its icon and name; null for other actions.
 * @param showLogo the button draws the Dast mark in place of the tap action's own icon.
 * @param choices the actions the long-press chooser lists: the fixed ones this device can run, then the apps a tap or
 *   a swipe up names.
 */
@Immutable
data class DastButtonState(
    val tap: DastButtonAction = DastButtonAction.Search,
    val swipeUp: DastButtonAction = DastButtonAction.Camera,
    val torchOn: Boolean = false,
    val tapApp: AppEntry? = null,
    val swipeApp: AppEntry? = null,
    val choices: List<DastButtonAction> = DastButtonAction.Fixed,
    val showLogo: Boolean = false,
)
