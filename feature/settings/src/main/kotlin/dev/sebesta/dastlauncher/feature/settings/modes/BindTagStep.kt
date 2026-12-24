package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.feature.settings.R

internal enum class BindTagStep(@param:StringRes val title: Int, @param:StringRes val text: Int) {
    Waiting(R.string.settings_mode_nfc_hold_title, R.string.settings_mode_nfc_hold_text),
    ChangingTag(R.string.settings_mode_nfc_hold_title, R.string.settings_mode_nfc_changing_text),
    SwitchedOff(R.string.settings_mode_nfc_off_title, R.string.settings_mode_nfc_off_text),
}
