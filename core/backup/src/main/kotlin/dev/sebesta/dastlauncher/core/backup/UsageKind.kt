package dev.sebesta.dastlauncher.core.backup

enum class UsageKind(val wire: String) {
    APP("app"),
    SHORTCUT("shortcut"),
    CONTACT("contact"),
    SETTING("setting"),
}
