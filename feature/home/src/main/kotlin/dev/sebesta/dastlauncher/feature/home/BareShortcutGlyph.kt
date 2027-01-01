package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.ThemedIconGlyph
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal suspend fun ShortcutRepository.bareGlyph(
    app: AppEntry,
    shortcutId: String,
    sizePx: Int,
    look: ShortcutLook,
    dispatcher: CoroutineDispatcher,
): ShortcutRowIcon? {
    if (look.ownColours) return null
    val symbol = symbol(app, shortcutId) ?: return null
    return withContext(dispatcher) {
        ThemedIconGlyph.of(symbol, sizePx, AppIconShape.Circle, look.tweaks)?.let { ShortcutRowIcon(it, themed = true) }
    }
}
