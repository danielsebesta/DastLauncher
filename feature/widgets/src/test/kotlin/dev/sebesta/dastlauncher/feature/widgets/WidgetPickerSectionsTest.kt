package dev.sebesta.dastlauncher.feature.widgets

import android.content.ComponentName
import android.os.Process
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPickerListEntry
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderItem
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint
import dev.sebesta.dastlauncher.feature.widgets.picker.sectionLetter
import dev.sebesta.dastlauncher.feature.widgets.picker.widgetPickerListModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
class WidgetPickerSectionsTest {
    @Test
    fun `groups sort under letter headers and rail jump targets the first item of each letter`() {
        val groups = listOf(
            group("Alza", "com.alza", "Alza clock"),
            group("Browser", "com.browser", "Tabs"),
            group("Calendar", "com.calendar", "Agenda"),
            group("1Password", "com.onepassword", "Vault"),
        )
        val model = widgetPickerListModel(groups)

        assertEquals(listOf("A", "B", "C", AppSection.OTHER), model.letters)
        assertEquals(0, model.firstIndexFor("A"))
        assertTrue(model.entries[0] is WidgetPickerListEntry.LetterHeader)
        assertEquals("A", (model.entries[0] as WidgetPickerListEntry.LetterHeader).letter)

        val browserLetterIndex = model.firstIndexFor("B")!!
        assertEquals(
            WidgetPickerListEntry.LetterHeader("B"),
            model.entries[browserLetterIndex],
        )
        assertEquals(
            "Browser",
            (model.entries[browserLetterIndex + 1] as WidgetPickerListEntry.AppHeader).group.appLabel,
        )

        val otherIndex = model.firstIndexFor(AppSection.OTHER)!!
        assertEquals(AppSection.OTHER, (model.entries[otherIndex] as WidgetPickerListEntry.LetterHeader).letter)
        assertEquals(
            "1Password",
            (model.entries[otherIndex + 1] as WidgetPickerListEntry.AppHeader).group.appLabel,
        )
    }

    @Test
    fun `search-filtered groups rebuild letters and drop empty sections`() {
        val all = listOf(
            group("Alza", "com.alza", "Alza clock"),
            group("Browser", "com.browser", "Tabs"),
            group("Calendar", "com.calendar", "Agenda"),
        )
        val filtered = all.filter { it.appLabel.contains("Cal", ignoreCase = true) }
        val model = widgetPickerListModel(filtered)

        assertEquals(listOf("C"), model.letters)
        assertNull(model.firstIndexFor("A"))
        assertEquals(0, model.firstIndexFor("C"))
        assertEquals(1, model.entries.count { it is WidgetPickerListEntry.Provider })
    }

    @Test
    fun `sectionLetter titlecases letters and maps symbols to other`() {
        assertEquals("A", sectionLetter("alza", Locale.ENGLISH))
        assertEquals("Č", sectionLetter("červená", Locale.forLanguageTag("cs")))
        assertEquals(AppSection.OTHER, sectionLetter("123 Photos", Locale.ENGLISH))
        assertEquals(AppSection.OTHER, sectionLetter("", Locale.ENGLISH))
    }

    private fun group(appLabel: String, packageName: String, widgetLabel: String): WidgetProviderGroup {
        val info = providerInfo(ComponentName(packageName, "$packageName.Widget"))
        val item = WidgetProviderItem(
            selection = ProviderSelection(
                info = info,
                profile = Process.myUserHandle(),
                label = widgetLabel,
                heightDp = 120,
            ),
            sizeHint = WidgetSizeHint.Cells(2, 1),
        )
        return WidgetProviderGroup(
            appLabel = appLabel,
            packageName = packageName,
            profile = Process.myUserHandle(),
            profileKind = WidgetProfileKind.Personal,
            providers = listOf(item),
        )
    }
}
