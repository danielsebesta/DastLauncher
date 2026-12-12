package dev.sebesta.dastlauncher.data.backup

enum class UsageKind(val wire: String) {
    APP("app"),
    SHORTCUT("shortcut"),
    CONTACT("contact"),
    SETTING("setting"),
}
