package dev.sebesta.dastlauncher.feature.settings

import android.net.Uri
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

sealed interface SettingsEvent {
    data class PageOpened(val page: SettingsPage) : SettingsEvent

    data class SearchQueryChanged(val query: String) : SettingsEvent

    data class SearchResultOpened(val entry: SearchableSetting) : SettingsEvent

    data object HighlightShown : SettingsEvent

    data object GuideRequested : SettingsEvent

    data object PageClosed : SettingsEvent

    data object Resumed : SettingsEvent

    data class ListDensitySelected(val density: ListDensity) : SettingsEvent

    data object UndoAppearance : SettingsEvent

    data class ThemeSelected(val theme: ThemeMode) : SettingsEvent

    data class PitchBlackChanged(val on: Boolean) : SettingsEvent

    data class WallpaperDimChanged(val percent: Int) : SettingsEvent

    data class IconTweaksChanged(val tweaks: IconTweaks) : SettingsEvent

    data class IconShapeSelected(val shape: AppIconShape) : SettingsEvent

    data class FontSelected(val font: LauncherFont) : SettingsEvent

    data class FontSizeSelected(val size: FontSize) : SettingsEvent

    data object FontFilePickRequested : SettingsEvent

    data class FontFileChosen(val uri: Uri) : SettingsEvent

    data object CustomFontSelected : SettingsEvent

    data object CustomFontRemoved : SettingsEvent

    data object FontImportErrorDismissed : SettingsEvent

    data object FontPickerUnavailable : SettingsEvent

    data class IconSourcePresetSelected(val preset: IconSourcePreset) : SettingsEvent

    data class IconPackSelected(val packageName: String?) : SettingsEvent

    data class ThumbSideSelected(val side: ThumbSide) : SettingsEvent

    data object BluetoothDeviceRequested : SettingsEvent

    data class NextEventChanged(val on: Boolean) : SettingsEvent

    data class BatteryPercentageChanged(val on: Boolean) : SettingsEvent

    data class StepsChanged(val on: Boolean) : SettingsEvent

    data class WeatherEnabledChanged(val on: Boolean) : SettingsEvent

    data class WeatherProviderSelected(val packageName: String?) : SettingsEvent

    data class WeatherTokenChanged(val token: String?) : SettingsEvent

    data class WeatherUnitSelected(val unit: WeatherUnit) : SettingsEvent

    data object ClockStyleRequested : SettingsEvent

    data class ClockTapActionSelected(val action: GlanceTapAction) : SettingsEvent

    data class DateTapActionSelected(val action: GlanceTapAction) : SettingsEvent

    data class ShowFavouriteLabelsChanged(val on: Boolean) : SettingsEvent

    data class ShowRailChanged(val on: Boolean) : SettingsEvent

    data class RailLookChanged(val look: RailLook) : SettingsEvent

    data class ShowRailLettersOnHomeChanged(val on: Boolean) : SettingsEvent

    data class TickPerLetterChanged(val on: Boolean) : SettingsEvent

    data class ShowSuggestionsChanged(val on: Boolean) : SettingsEvent

    data class SortWithinSectionByUsageChanged(val on: Boolean) : SettingsEvent

    data class HideStatusBarChanged(val on: Boolean) : SettingsEvent

    data class HomeRotationSelected(val rotation: HomeRotation) : SettingsEvent

    data class DastButtonChanged(val button: DastButtonSettings) : SettingsEvent

    data class RespectDoNotDisturbChanged(val on: Boolean) : SettingsEvent

    data class NotificationRuleChanged(val change: NoticeRuleChange) : SettingsEvent

    data class SummaryScheduleChanged(val schedule: SummarySchedule) : SettingsEvent

    data class PrivateSpaceHideWhenLockedChanged(val on: Boolean) : SettingsEvent

    data class WebEngineSelected(val id: String) : SettingsEvent

    data class SearchContactsChanged(val enabled: Boolean) : SettingsEvent

    data class SearchSuggestionsChanged(val enabled: Boolean) : SettingsEvent

    data class SearchCalculatorChanged(val enabled: Boolean) : SettingsEvent

    data class GestureActionSelected(val gesture: ConfigurableGesture, val action: GestureAction) : SettingsEvent

    data object GesturesResetRequested : SettingsEvent

    data object OpenAccessibilitySettingsRequested : SettingsEvent

    sealed interface HomeAppEvent : SettingsEvent

    data object OpenHomeSettingsRequested : HomeAppEvent

    data object TryHomeRequested : HomeAppEvent

    data object OpenAppInfoRequested : SettingsEvent

    data class OpenLinkRequested(val link: SettingsLink) : SettingsEvent

    data object WhatsNewRequested : SettingsEvent

    data object RestartRequested : SettingsEvent
}
