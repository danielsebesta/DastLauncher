package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.data.settings.SettingId
import dev.sebesta.dastlauncher.data.settings.SettingSection
import java.text.Normalizer
import java.util.Locale

/**
 * Finds settings by section name, row title and the spec's synonyms.
 * Matching ignores case and accents. Results are setting ids in list order.
 */
internal object SettingsSearch {
    fun search(query: String): List<SettingId> {
        val queryWords = words(normalize(query))
        if (queryWords.isEmpty()) {
            return emptyList()
        }
        return catalog
            .filter { entry -> entry.phrases.any { phrase -> matches(queryWords, phrase) } }
            .map { entry -> entry.id }
    }

    private data class IndexedSetting(
        val id: SettingId,
        val phrases: List<List<String>>,
    )

    private val sectionSynonyms: Map<SettingSection, List<String>> = mapOf(
        SettingSection.AppListAndRail to listOf("drawer"),
        SettingSection.Gestures to listOf("swipe", "flick"),
    )

    private val wordSeparators = Regex("[^\\p{L}\\p{N}]+")

    private val catalog: List<IndexedSetting> = listOf(
        indexed(SettingId.Theme, "Theme", "System", "Light", "Dark"),
        indexed(
            SettingId.BlackBackground,
            "Black background in dark theme",
            "dark mode",
            "night mode",
            "noční režim",
            "amoled",
            "pitch black",
            "oled",
        ),
        indexed(
            SettingId.AccentSource,
            "Accent source",
            "Wallpaper",
            "Preset",
            "Custom",
            "colour",
            "color",
            "material you",
            "dynamic",
            "wallpaper colours",
            "custom colour",
        ),
        indexed(SettingId.PresetAccent, "Preset accent"),
        indexed(SettingId.CustomAccent, "Custom accent"),
        indexed(SettingId.WallpaperDim, "Wallpaper dim", "brightness", "darken"),
        indexed(SettingId.Font, "Font", "typeface", "text", "letters"),
        indexed(SettingId.ClockStyle, "Clock style", "time", "clock face", "digits"),
        indexed(SettingId.ListDensity, "List density", "compact", "spacing", "rows", "size"),
        indexed(SettingId.IconPacks, "Icon packs"),
        indexed(SettingId.ThemedIcons, "Themed icons", "icon theme", "monochrome"),
        indexed(SettingId.IconShape, "Icon shape"),
        indexed(SettingId.ShowIcons, "Show icons"),
        indexed(SettingId.ShowLabels, "Show labels"),
        indexed(SettingId.Language, "Language", "jazyk"),
        indexed(SettingId.HomeScreenApp, "Home screen app"),
        indexed(
            SettingId.ThumbSide,
            "Thumb side",
            "Left",
            "Right",
            "left-handed",
            "lefty",
            "mirror",
            "handedness",
        ),
        indexed(SettingId.Favourites, "Favourites", "dock"),
        indexed(SettingId.GlanceNextEvent, "Next event", "Glance slot"),
        indexed(SettingId.GlanceAlarm, "Alarm", "Glance slot"),
        indexed(SettingId.GlanceBattery, "Battery", "Glance slot"),
        indexed(SettingId.ClockTapOpens, "Clock tap opens"),
        indexed(SettingId.DateTapOpens, "Date tap opens"),
        indexed(SettingId.Weather, "Weather from an installed app"),
        indexed(SettingId.GlanceSearchButton, "Search button in glance header"),
        indexed(SettingId.TouchStripWidth, "Touch strip width"),
        indexed(SettingId.LiftOpensApp, "Lifting over an app opens it"),
        indexed(SettingId.ShowCurrentLetter, "Show only the current letter while scrubbing"),
        indexed(SettingId.HapticTick, "Haptic tick per letter"),
        indexed(SettingId.HiddenApps, "Hidden apps"),
        indexed(SettingId.SearchSourceApps, "Apps"),
        indexed(SettingId.SearchSourceShortcuts, "Shortcuts"),
        indexed(SettingId.SearchSourceContacts, "Contacts"),
        indexed(SettingId.SearchSourceCalendar, "Calendar"),
        indexed(SettingId.SearchSourceLauncherSettings, "Launcher settings"),
        indexed(SettingId.SearchSourceFiles, "Files"),
        indexed(SettingId.SearchSourceCalculator, "Calculator"),
        indexed(SettingId.SearchSourceUnitConverter, "Unit converter"),
        indexed(SettingId.EnterOpensBestMatch, "Enter opens the best match"),
        indexed(SettingId.WebSearchEngine, "Web search engine"),
        indexed(SettingId.LearnFromUsage, "Learn from usage"),
        indexed(SettingId.ClearUsageHistory, "Clear usage history"),
        indexed(SettingId.OpenKeyboardWithSearch, "Open keyboard with search"),
        indexed(SettingId.Previews, "Previews under favourites"),
        indexed(SettingId.NotificationBadgeStyle, "Notification badge style", "badges", "dots"),
        indexed(SettingId.ShowSilentNotifications, "Show silent notifications"),
        indexed(SettingId.RespectDoNotDisturb, "Respect Do Not Disturb", "do not disturb", "dnd"),
        indexed(SettingId.MediaControls, "Media controls"),
        indexed(SettingId.WidgetPage, "Widget page"),
        indexed(SettingId.ManageWidgets, "Manage widgets"),
        indexed(SettingId.SwipeUp, "Swipe up on home"),
        indexed(SettingId.SwipeDown, "Swipe down on home", "notifications", "shade", "quick settings"),
        indexed(SettingId.DoubleTap, "Double-tap on empty space", "tap twice"),
        indexed(SettingId.LongPress, "Long-press on empty space", "press and hold"),
        indexed(SettingId.HomePressedWhileHome, "Home pressed while home", "home button"),
        indexed(SettingId.RowSwipeTowardThumb, "Row swipe toward the thumb side"),
        indexed(SettingId.RowSwipeTowardOtherSide, "Row swipe toward the other side"),
        indexed(SettingId.LockScreenService, "Lock screen service", "screen off", "accessibility service"),
        indexed(SettingId.WorkAppsPlacement, "Work apps placement"),
        indexed(SettingId.ShowPrivateSpace, "Show Private Space"),
        indexed(SettingId.IncludeUsageHistory, "Include usage history in exports"),
        indexed(SettingId.Export, "Export"),
        indexed(SettingId.Import, "Import", "restore"),
        indexed(SettingId.UndoLastImport, "Undo last import"),
        indexed(SettingId.ResetAllSettings, "Reset all settings"),
        indexed(SettingId.Version, "Version"),
        indexed(SettingId.Licences, "Licences"),
        indexed(SettingId.Source, "Source"),
        indexed(SettingId.Troubleshooting, "Troubleshooting"),
    )

    init {
        check(catalog.map { entry -> entry.id } == SettingId.entries) {
            "Search catalogue must list every setting once, in list order."
        }
    }

    private fun indexed(id: SettingId, title: String, vararg phrases: String): IndexedSetting {
        val raw = mutableListOf(sectionName(id.section), title)
        raw += phrases
        sectionSynonyms[id.section]?.let(raw::addAll)
        return IndexedSetting(
            id = id,
            phrases = raw.map { phrase -> words(normalize(phrase)) }.filter { phrase -> phrase.isNotEmpty() },
        )
    }

    private fun sectionName(section: SettingSection): String = when (section) {
        SettingSection.Appearance -> "Appearance"
        SettingSection.Home -> "Home"
        SettingSection.AppListAndRail -> "App list and rail"
        SettingSection.Search -> "Search"
        SettingSection.NotificationsAndMedia -> "Notifications and media"
        SettingSection.Widgets -> "Widgets"
        SettingSection.Gestures -> "Gestures"
        SettingSection.ProfilesAndPrivacy -> "Profiles and privacy"
        SettingSection.BackupAndReset -> "Backup and reset"
        SettingSection.About -> "About"
    }

    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text, Normalizer.Form.NFKD)
        val stripped = buildString(decomposed.length) {
            for (character in decomposed) {
                if (character.category != CharCategory.NON_SPACING_MARK) {
                    append(character)
                }
            }
        }
        return wordSeparators.replace(stripped.lowercase(Locale.ROOT), " ").trim()
    }

    private fun words(normalized: String): List<String> =
        if (normalized.isEmpty()) emptyList() else normalized.split(' ')

    private fun matches(queryWords: List<String>, phraseWords: List<String>): Boolean =
        queryWords.size <= phraseWords.size &&
            (0..phraseWords.size - queryWords.size).any { start ->
                queryWords.indices.all { index ->
                    phraseWords[start + index].startsWith(queryWords[index])
                }
            }
}
