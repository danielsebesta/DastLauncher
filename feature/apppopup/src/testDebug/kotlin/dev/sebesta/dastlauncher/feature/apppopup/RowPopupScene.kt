package dev.sebesta.dastlauncher.feature.apppopup

import dev.sebesta.dastlauncher.core.model.ProfileKind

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
                    progress = RowProgress(fraction = 0.4f),
                ),
            ),
        ),
    ),

    Sending(
        RowPopupUiState(
            content = content().copy(replies = mapOf("a" to ReplyStatus.Sending)),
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

    ShortcutsOnly(
        RowPopupUiState(
            content = content(),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
        ),
    ),

    Empty(
        RowPopupUiState(
            content = content(shortcuts = emptyList()),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
        ),
    ),
    WidgetInvitation(
        RowPopupUiState(
            content = content(shortcuts = emptyList()).copy(publishesWidgets = true),
            anchor = RowAnchor(left = 0, top = 400, right = 720, bottom = 520),
        ),
    ),
    AccessPrompt(
        RowPopupUiState(
            content = content().copy(notificationAccessOff = true),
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
