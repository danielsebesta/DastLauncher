package dev.sebesta.dastlauncher.feature.settings

import android.net.Uri
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.ThemePreset
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/** What the user does in settings. */
sealed interface SettingsEvent {
    data class PageOpened(val page: SettingsPage) : SettingsEvent

    /** The root's search field changed. */
    data class SearchQueryChanged(val query: String) : SettingsEvent

    /** A search result was chosen: its page opens and points at the row. */
    data class SearchResultOpened(val entry: SearchableSetting) : SettingsEvent

    /** The row a search result asked for has been shown. */
    data object HighlightShown : SettingsEvent

    /** Back on a page: settings return to the root. */
    data object PageClosed : SettingsEvent

    /** Settings came to the foreground; the home role is read again (settings spec rule 11). */
    data object Resumed : SettingsEvent

    data class ThemeSelected(val theme: ThemeMode) : SettingsEvent

    data class AccentChanged(val accent: AccentSource) : SettingsEvent

    data class PitchBlackChanged(val on: Boolean) : SettingsEvent

    data class WallpaperDimChanged(val percent: Int) : SettingsEvent

    /** The icon rework: derived themed glyphs, contrast boost and inversion. */
    data class IconTweaksChanged(val tweaks: IconTweaks) : SettingsEvent

    data class IconShapeSelected(val shape: AppIconShape) : SettingsEvent

    /** A bundled family or the system font, the choices that are not a picked file (parity C7). */
    data class FontSelected(val font: LauncherFont) : SettingsEvent

    /** The launcher's own text size, a step of the type scale (parity C7). */
    data class FontSizeSelected(val size: FontSize) : SettingsEvent

    /** The Font dialog's "Add a font file" action; the host opens the document picker for it. */
    data object FontFilePickRequested : SettingsEvent

    /** The document picker returned a font candidate; the host forwards its uri here. */
    data class FontFileChosen(val uri: Uri) : SettingsEvent

    /** The Font dialog's "Remove font file" action: the choice falls back to the bundled or system font. */
    data object CustomFontRemoved : SettingsEvent

    /** The font error dialog's dismiss; also reported when the picker itself could not be opened. */
    data object FontImportErrorDismissed : SettingsEvent

    /** The host could not open the document picker at all. */
    data object FontPickerUnavailable : SettingsEvent

    /** A ready-made theme from the Themes carousel; writes the whole appearance at once (parity C13). */
    data class ThemePresetSelected(val preset: ThemePreset) : SettingsEvent

    /** The theme-apply reveal finished or was skipped; the request is cleared (parity C14). */
    data object ThemeRevealFinished : SettingsEvent

    data class ThemedIconsChanged(val on: Boolean) : SettingsEvent

    /** A built-in [IconSourcePreset] row on the icon-pack picker. */
    data class IconSourcePresetSelected(val preset: IconSourcePreset) : SettingsEvent

    /** An installed icon pack, or null for System defaults. Prefer [IconSourcePresetSelected] for presets. */
    data class IconPackSelected(val packageName: String?) : SettingsEvent

    data class UnknownAppIconFallbackSelected(val fallback: UnknownAppIconFallback) : SettingsEvent

    data class ThumbSideSelected(val side: ThumbSide) : SettingsEvent

    /** The glance header's clock style, kept by the glance preferences the header itself reads. */
    data class GlanceClockStyleSelected(val style: GlanceClockStyle) : SettingsEvent

    /** What a tap on the glance clock runs, kept by the same glance preferences (glance spec section 4). */
    data class ClockTapActionSelected(val action: GlanceTapAction) : SettingsEvent

    /** What a tap on the glance date runs, kept by the same glance preferences (glance spec section 4). */
    data class DateTapActionSelected(val action: GlanceTapAction) : SettingsEvent

    data class ShowFavouriteLabelsChanged(val on: Boolean) : SettingsEvent

    data class ShowRailChanged(val on: Boolean) : SettingsEvent

    data class TickPerLetterChanged(val on: Boolean) : SettingsEvent

    /** The suggested most-used apps at the end of the favourites block (parity H5). */
    data class ShowSuggestionsChanged(val on: Boolean) : SettingsEvent

    /** Ordering apps inside each letter by usage instead of alphabetically (parity L6). */
    data class SortWithinSectionByUsageChanged(val on: Boolean) : SettingsEvent

    /** Home hides the system status bar; a swipe from the top edge reveals it transiently (parity C10). */
    data class HideStatusBarChanged(val on: Boolean) : SettingsEvent

    /** Whether home may rotate with the device or stays portrait (parity T6). */
    data class HomeRotationSelected(val rotation: HomeRotation) : SettingsEvent

    /** The Dast Button, written whole: shown or not, its tap and its swipe up (parity L7, X5). */
    data class DastButtonChanged(val button: DastButtonSettings) : SettingsEvent

    /** Home hides the badges and previews the system suppressed under Do Not Disturb. */
    data class RespectDoNotDisturbChanged(val on: Boolean) : SettingsEvent

    /** The scheduled notification summary: its switch or its times changed (parity N5). */
    data class SummaryScheduleChanged(val schedule: SummarySchedule) : SettingsEvent

    /** The Private space "hide when locked" switch, Android 15's own setting (app index spec rule 54). */
    data class PrivateSpaceHideWhenLockedChanged(val on: Boolean) : SettingsEvent

    data class WebEngineSelected(val id: String) : SettingsEvent

    data class SearchContactsChanged(val enabled: Boolean) : SettingsEvent

    data class SearchSuggestionsChanged(val enabled: Boolean) : SettingsEvent

    data class SearchCalculatorChanged(val enabled: Boolean) : SettingsEvent

    /** One binding row picked an action; an app choice is already resolved to its package and profile. */
    data class GestureActionSelected(val gesture: ConfigurableGesture, val action: GestureAction) : SettingsEvent

    /** "Reset this section": every binding back to its default (gestures spec rule 29). */
    data object GesturesResetRequested : SettingsEvent

    /** The lock service rows: the host opens the system's accessibility settings page. */
    data object OpenAccessibilitySettingsRequested : SettingsEvent

    /** The "Home screen app" row: the host opens the system's default-home-app page. */
    data object OpenHomeSettingsRequested : SettingsEvent

    /** The "App info" row: the host opens the system's page for DastLauncher. */
    data object OpenAppInfoRequested : SettingsEvent

    data class OpenLinkRequested(val link: SettingsLink) : SettingsEvent
}
