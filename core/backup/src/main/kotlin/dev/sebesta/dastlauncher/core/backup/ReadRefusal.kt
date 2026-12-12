package dev.sebesta.dastlauncher.core.backup

enum class ReadRefusal {
    UNREADABLE,
    WRONG_FORMAT,
    TOO_LARGE,
    ;

    val message: String
        get() = when (this) {
            UNREADABLE -> "The file is invalid."
            WRONG_FORMAT -> "The file is not a DastLauncher backup."
            TOO_LARGE -> "The file is larger than 5 MB."
        }
}
