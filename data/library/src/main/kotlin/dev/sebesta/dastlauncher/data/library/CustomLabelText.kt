package dev.sebesta.dastlauncher.data.library

internal sealed interface CustomLabelText {
    data object Clear : CustomLabelText

    data object Rejected : CustomLabelText

    data class Value(val text: String) : CustomLabelText
}

/** Blank text clears the custom label. White space is trimmed before the length check. */
internal fun customLabelText(raw: String): CustomLabelText {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> CustomLabelText.Clear
        trimmed.length > MAX_CUSTOM_LABEL_LENGTH -> CustomLabelText.Rejected
        else -> CustomLabelText.Value(trimmed)
    }
}
