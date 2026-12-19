package dev.sebesta.dastlauncher.data.settings

sealed interface FontImportResult {
    data class Installed(val font: CustomFont) : FontImportResult

    data class Rejected(val reason: Rejection) : FontImportResult

    enum class Rejection {
        TooLarge,

        NotAFont,

        Unreadable,
    }
}
