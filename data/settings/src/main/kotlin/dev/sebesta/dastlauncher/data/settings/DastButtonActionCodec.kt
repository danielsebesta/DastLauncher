package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.GestureAction

/**
 * The stored form of a [DastButtonAction]: a stable name, with an app as
 * `open_app|<package>|<activity>|<profile>`, the same payload an "Open an app" gesture stores, and an app shortcut as
 * `shortcut|<package>|<activity>|<profile>|<shortcut id>`, the id last because it is the app's own string. An
 * unknown or damaged value, such as one a newer version wrote, reads as the caller's default.
 */
internal object DastButtonActionCodec {
    private const val OPEN_APP_PREFIX = "open_app|"
    private const val SHORTCUT_PREFIX = "shortcut|"
    private const val SHORTCUT_PARTS = 5

    fun encode(action: DastButtonAction): String = when (action) {
        is DastButtonAction.OpenApp -> GestureActionCodec.encode(action.target)

        is DastButtonAction.Shortcut ->
            SHORTCUT_PREFIX +
                GestureActionCodec.encode(action.app).removePrefix(OPEN_APP_PREFIX) + "|" + action.shortcutId

        else -> NAMES.getValue(action)
    }

    fun decode(raw: String?, default: DastButtonAction): DastButtonAction {
        val value = raw?.trim().orEmpty()
        if (value.startsWith(OPEN_APP_PREFIX)) {
            val target = GestureActionCodec.decode(value, GestureAction.Nothing) as? GestureAction.OpenApp
            return target?.let(DastButtonAction::OpenApp) ?: default
        }
        if (value.startsWith(SHORTCUT_PREFIX)) return decodeShortcut(value) ?: default
        return BY_NAME[value] ?: default
    }

    private fun decodeShortcut(value: String): DastButtonAction.Shortcut? {
        val parts = value.split("|", limit = SHORTCUT_PARTS)
        if (parts.size != SHORTCUT_PARTS || parts.last().isBlank()) return null
        val app = GestureActionCodec.decode(
            OPEN_APP_PREFIX + parts.subList(1, SHORTCUT_PARTS - 1).joinToString("|"),
            GestureAction.Nothing,
        ) as? GestureAction.OpenApp ?: return null
        return DastButtonAction.Shortcut(app, parts.last())
    }

    /** The name of a fixed action, also its backup wire value; null for an app. */
    fun nameOf(action: DastButtonAction): String? = NAMES[action]

    /** The fixed action stored under [name], or null when this version does not know it. */
    fun fixed(name: String?): DastButtonAction? = BY_NAME[name]

    private val NAMES: Map<DastButtonAction, String> = mapOf(
        DastButtonAction.Search to "search",
        DastButtonAction.Flashlight to "flashlight",
        DastButtonAction.Camera to "camera",
        DastButtonAction.NotificationSummary to "notification_summary",
        DastButtonAction.QuickActions to "quick_actions",
        DastButtonAction.LockScreen to "lock_screen",
        DastButtonAction.NotificationShade to "notification_shade",
        DastButtonAction.AddWidget to "add_widget",
        DastButtonAction.OpenSettings to "open_settings",
        DastButtonAction.Calculator to "calculator",
        DastButtonAction.Alarms to "alarms",
        DastButtonAction.Calendar to "calendar",
        DastButtonAction.VoiceAssistant to "voice_assistant",
        DastButtonAction.Nothing to "nothing",
    )

    private val BY_NAME: Map<String, DastButtonAction> = NAMES.entries.associate { (action, name) -> name to action }
}

/** The legacy `:core:datastore` action-button values ("Search", "Camera"), read once to carry them over. */
internal fun legacyActionButtonAction(raw: String?): DastButtonAction? = when (raw) {
    "Search" -> DastButtonAction.Search
    "Camera" -> DastButtonAction.Camera
    else -> null
}
