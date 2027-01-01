package dev.sebesta.dastlauncher.data.library

import dev.sebesta.dastlauncher.core.model.HiddenLevel

internal suspend fun LibraryDatabase.rename(target: LibraryTarget, text: String): Boolean {
    val identity = target.identity() ?: return false
    if (target is LibraryTarget.Shortcut && !isShortcutPinned(identity)) return false
    return when (val label = customLabelText(text)) {
        CustomLabelText.Clear -> {
            customisationDao().deleteLabel(identity)
            true
        }

        CustomLabelText.Rejected -> false

        is CustomLabelText.Value -> {
            customisationDao().upsertLabel(target.toLabelEntity(identity, label.text))
            true
        }
    }
}

internal suspend fun LibraryDatabase.setHiddenLevel(key: AppKey, level: HiddenLevel): Boolean {
    val identity = key.identity() ?: return false
    when (level) {
        HiddenLevel.Shown -> customisationDao().deleteHidden(identity)
        HiddenLevel.SearchOnly -> customisationDao().upsertHidden(key.toHiddenEntity(identity, HIDDEN_SEARCH_ONLY))
        HiddenLevel.Never -> customisationDao().upsertHidden(key.toHiddenEntity(identity, HIDDEN_NEVER))
    }
    return true
}

internal suspend fun LibraryDatabase.setPopupContent(key: AppKey, hidden: Set<PopupContentBlock>): Boolean {
    val identity = key.identity() ?: return false
    if (hidden.isEmpty()) {
        customisationDao().deletePopupContent(identity)
    } else {
        customisationDao().upsertPopupContent(key.toPopupContentEntity(identity, hidden))
    }
    return true
}
