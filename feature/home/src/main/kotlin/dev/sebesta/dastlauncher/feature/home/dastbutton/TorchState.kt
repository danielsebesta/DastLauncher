package dev.sebesta.dastlauncher.feature.home.dastbutton

/**
 * The flashlight as the system reports it. [available] drops while another app holds the camera; [on] follows
 * the torch wherever it was switched, so the Dast Button's icon never disagrees with the quick settings tile.
 */
internal data class TorchState(val available: Boolean = false, val on: Boolean = false)
