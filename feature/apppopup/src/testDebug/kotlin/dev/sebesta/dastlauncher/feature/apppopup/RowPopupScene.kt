package dev.sebesta.dastlauncher.feature.apppopup

import dev.sebesta.dastlauncher.core.model.ProfileKind

/** The states the Row popup is recorded in. The anchor is in pixels of the 720 x 1280 test window. */
internal enum class RowPopupScene(val state: RowPopupUiState) {
    Full(
        RowPopupUiState(
            content = content(),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
            notifications = listOf(
                RowNotification(
                    key = "a",
                    title = "Alice",
                    body = "On my way, five minutes",
                    postedAtMillis = NOW - TWO_MINUTES,
                    actions = listOf(RowNotificationAction("mute", "Mute")),
                    reply = RowNotificationReply("reply-a", "Reply", choices = listOf("On my way", "Be right there")),
                ),
                RowNotification(
                    key = "b",
                    title = "Downloading map",
                    body = "Prague",
                    postedAtMillis = NOW - TWO_MINUTES * 5,
                    clearable = false,
                    progress = 0.4f,
                ),
            ),
        ),
    ),

    /** The first card's reply is in flight: the card shows "Sending…" instead of the field. */
    Sending(
        RowPopupUiState(
            content = content().copy(sendingReplyKeys = setOf("a")),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
            notifications = listOf(
                RowNotification(
                    key = "a",
                    title = "Alice",
                    body = "On my way",
                    postedAtMillis = NOW - TWO_MINUTES,
                    reply = RowNotificationReply("reply-a", "Reply", choices = listOf("On my way")),
                ),
            ),
        ),
    ),
    BottomRow(
        RowPopupUiState(
            content = content(),
            anchor = RowAnchor(left = 0, top = 1050, right = 720, bottom = 1170),
            notifications = listOf(RowNotification("a", "Alice", "On my way", postedAtMillis = NOW - TWO_MINUTES)),
        ),
    ),

    /**
     * No widget and no notifications: a tight card of header, shortcuts and "More options", with no Notifications
     * heading and no empty line. One shortcut has its own icon, one has none.
     */
    ShortcutsOnly(
        RowPopupUiState(
            content = content(),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
        ),
    ),

    /** No notifications and no shortcuts: no section headings at all, only the header, one line and "More options". */
    Empty(
        RowPopupUiState(
            content = content(shortcuts = emptyList()),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
        ),
    ),
    WorkPaused(
        RowPopupUiState(
            content = content(profile = ProfileKind.Work, workPaused = true),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
        ),
    ),
    PrivateSpace(
        RowPopupUiState(
            content = content(profile = ProfileKind.Private),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
            notifications = listOf(RowNotification("a", "Alice", "On my way", postedAtMillis = NOW - TWO_MINUTES)),
        ),
    ),
}

internal const val NOW = 1_000_000_000L
private const val TWO_MINUTES = 120_000L

private fun content(
    profile: ProfileKind = ProfileKind.Personal,
    workPaused: Boolean = false,
    shortcuts: List<PopupShortcut> = listOf(
        PopupShortcut(id = "navigate", shortLabel = "Navigate home", longLabel = "", rank = 0, manifest = true),
        PopupShortcut(id = "traffic", shortLabel = "Show traffic", longLabel = "", rank = 0, manifest = false),
    ),
) = AppSheetContent(
    entryId = "maps",
    shownName = "Maps",
    systemLabel = "Maps",
    profile = profile,
    workPaused = workPaused,
    capabilities = SheetCapabilities(pinShortcuts = false),
    shortcuts = shortcuts,
)
