package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.ChoiceDef
import dev.sebesta.dastlauncher.data.backup.internal.FlagDef
import dev.sebesta.dastlauncher.data.backup.internal.ListDef
import dev.sebesta.dastlauncher.data.backup.internal.NumberDef
import dev.sebesta.dastlauncher.data.backup.internal.SettingCatalog
import dev.sebesta.dastlauncher.data.backup.internal.TextDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.time.LocalDate

class BackupEveryFieldRoundTripTest {
    @Test
    fun everySettingSurvivesTheFileWithAValueThatIsNotItsDefault() {
        val written = everyFieldDocument()
        val read = BackupCodec.parse(BackupCodec.serialise(written).encodeToByteArray()) as BackupReady

        assertEquals(emptySet<BackupSection>(), read.invalidSections)
        assertEquals(written.settings, read.document.settings)
    }

    @Test
    fun everyLayoutFieldSurvivesTheFile() {
        val written = everyFieldDocument()
        val read = BackupCodec.parse(BackupCodec.serialise(written).encodeToByteArray()) as BackupReady

        assertEquals(written.layout, read.document.layout)
        assertEquals(written.webSearch, read.document.webSearch)
        assertEquals(written.usageHistory, read.document.usageHistory)
        assertEquals(written, read.document)
    }

    @Test
    fun noSettingIsLeftAtItsDefaultSoAForgottenFieldFails() {
        val settings = everyFieldSettings()

        for (definition in SettingCatalog.definitions) {
            val value: Any? = when (definition) {
                is FlagDef -> settings.flags[definition.key]
                is NumberDef -> settings.numbers[definition.key]
                is TextDef -> settings.texts[definition.key]
                is ChoiceDef -> settings.choices[definition.key]
                is ListDef -> settings.lists[definition.key]
            }
            val default: Any? = when (definition) {
                is FlagDef -> definition.default
                is NumberDef -> definition.default
                is TextDef -> definition.default
                is ChoiceDef -> definition.default.takeIf { definition.allowed.size > 1 }
                is ListDef -> emptyList<String>()
            }
            assertNotEquals(definition.key, default, value)
        }
    }

    private fun everyFieldDocument(): BackupDocument = BackupDocument(
        formatVersion = BackupCodec.FORMAT_VERSION,
        appVersion = "0.1.8",
        writtenOn = LocalDate.of(2026, 12, 24),
        settings = everyFieldSettings(),
        webSearch = WebSearchChoice(
            defaultEngineId = WebSearchId.BRAVE,
            engines = listOf(
                WebSearchEngine(WebSearchId.BRAVE, enabled = true, name = null, address = null),
                WebSearchEngine(WebSearchId.GOOGLE, enabled = false, name = null, address = null),
            ),
        ),
        layout = everyFieldLayout(),
        usageHistory = listOf(UsageRecord(UsageKind.APP, "com.example.mail/.Inbox", ProfileKind.WORK, 42, 1_700_000)),
    )

    private fun everyFieldSettings(): BackupSettings {
        val flags = linkedMapOf<String, Boolean>()
        val numbers = linkedMapOf<String, Int>()
        val texts = linkedMapOf<String, String>()
        val choices = linkedMapOf<String, String>()
        val lists = linkedMapOf<String, List<String>>()
        for (definition in SettingCatalog.definitions) {
            when (definition) {
                is FlagDef -> flags[definition.key] = !definition.default
                is NumberDef -> numbers[definition.key] = otherNumber(definition)
                is TextDef -> texts[definition.key] = "value-of-${definition.key}"
                is ChoiceDef -> choices[definition.key] = otherChoice(definition)
                is ListDef -> lists[definition.key] = listOf("com.example.a/.Main/personal", "com.example.b")
            }
        }
        return BackupSettings(flags, numbers, texts, choices, lists)
    }

    private fun otherNumber(definition: NumberDef): Int =
        if (definition.range.last != definition.default) definition.range.last else definition.range.first

    private fun otherChoice(definition: ChoiceDef): String = definition.allowed
        .filterNot { it in PAYLOAD_CHOICES || it == SettingKey.THEME_PURE_BLACK }
        .firstOrNull { it != definition.default }
        ?: definition.default

    private fun everyFieldLayout(): BackupLayout {
        val mail = AppReference("com.example.mail", ".Inbox", ProfileKind.PERSONAL)
        val work = AppReference("com.example.work", ".Main", ProfileKind.WORK)
        return BackupLayout(
            favourites = listOf(Favourite(mail, order = 3)),
            folders = listOf(BackupFolder("Trips", order = 4, items = listOf(mail, work))),
            renames = listOf(AppRename(work, "Office")),
            hiddenApps = listOf(HiddenApp(mail, HiddenLevel.SEARCH_ONLY), HiddenApp(work, HiddenLevel.NEVER)),
            popupContent = listOf(PopupContentOverride(work, setOf(PopupContentBlock.SHORTCUTS))),
            iconChoices = listOf(
                IconChoice(mail, "com.example.icons", "inbox", notation = "3|pack|com.example.icons|inbox|1|1|c=inv=1"),
                IconChoice(work, "", "", notation = "3|mono|W|T|c=size=120"),
            ),
            widgets = listOf(everyFieldWidget()),
            listedShortcuts = listOf(
                ListedShortcut(
                    packageName = "com.example.mail",
                    shortcutId = "compose",
                    profileKind = ProfileKind.WORK,
                    favouriteOrder = 5,
                    folder = ListedShortcutFolder("Trips", order = 4, memberOrder = 2),
                    customLabel = "Write",
                ),
            ),
            modes = listOf(
                BackupMode(
                    id = "evening",
                    name = "Evening",
                    favourites = listOf(work),
                    hidden = listOf(mail),
                    scheduleDays = listOf(6, 7),
                    scheduleStartMinute = 1200,
                    scheduleEndMinute = 1380,
                    followsDoNotDisturb = true,
                    nfcTagId = "04a1b2c3d4e5f6",
                    monochrome = true,
                ),
            ),
        )
    }

    private fun everyFieldWidget(): WidgetPlacement = WidgetPlacement(
        providerPackage = "com.example.weather",
        providerClass = ".Forecast",
        profileKind = ProfileKind.WORK,
        layout = WidgetLayout(
            surface = WidgetSurface.APP_SHEET,
            hostAppKey = "com.example.mail/.Inbox",
            stackId = "stack-9",
            stackOrder = 1,
            heightDp = 180,
            savedLabel = "Forecast",
            fullWidth = true,
            sortOrder = 2,
            fillsScreen = false,
            replacesClock = true,
        ),
    )

    private companion object {
        val PAYLOAD_CHOICES = setOf(
            SettingKey.OPEN_APP,
            SettingKey.OPEN_AN_APP,
            SettingKey.DAST_ACTION_OPEN_APP,
            SettingKey.DAST_ACTION_SHORTCUT,
        )
    }
}
