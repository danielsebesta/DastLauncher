package dev.sebesta.dastlauncher.data.settings

/**
 * What picking a font document came to (parity C8). The file is copied into private storage only when it loads
 * as a font and stays small enough; anything else is refused and nothing is kept.
 */
sealed interface FontImportResult {
    /** The file was copied, validated and stored; [font] is the reference settings should keep. */
    data class Installed(val font: CustomFont) : FontImportResult

    /** The file was refused; [reason] says why, for the message the settings page shows. */
    data class Rejected(val reason: Rejection) : FontImportResult

    /** Why a picked document was not kept. */
    enum class Rejection {
        /** The document declares or copies to more than the size cap. */
        TooLarge,

        /** The bytes do not load as a font. */
        NotAFont,

        /** The document could not be opened or copied at all. */
        Unreadable,
    }
}
