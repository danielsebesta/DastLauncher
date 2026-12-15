package dev.sebesta.dastlauncher.data.settings

/**
 * The font file the user picked in Settings > Appearance > Font (parity C8).
 *
 * Only the reference travels through settings and backup: [fileName] names the copy kept in the app's private
 * `files/fonts` directory, [displayName] is the name the picker showed and the settings row repeats. The file
 * itself is never exported; a backup that asks for a custom font keeps this reference only while the file is
 * still on the device.
 *
 * @param displayName null when the picker gave no name; the row falls back to a generic label.
 */
data class CustomFont(
    val fileName: String,
    val displayName: String? = null,
)
