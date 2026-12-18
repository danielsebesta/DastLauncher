package dev.sebesta.dastlauncher.feature.widgets.picker

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.os.Process
import android.os.UserHandle
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
class WidgetPickerSectionsTest {
    @Test
    fun `accented and plain first letters never repeat a section header`() {
        // Collation order: Abc (A), Ábc (Á), Apple (A). The picker LazyColumn keys rows by letter,
        // so a second "A" header crashed it with a duplicate-key IllegalArgumentException.
        val model = widgetPickerListModel(
            groups = listOf(
                group("Apple", "com.example.apple"),
                group("Ábc", "com.example.abc-accented"),
                group("Abc", "com.example.abc"),
            ),
            suggestions = emptyList(),
            expandedKeys = emptySet(),
            locale = Locale.GERMAN,
        )

        val headers = model.entries
            .filterIsInstance<WidgetPickerListEntry.LetterHeader>()
            .map { it.letter }
        assertEquals(headers.distinct(), headers)
        assertEquals(model.letters.distinct(), model.letters)
        assertEquals(
            3,
            model.entries.filterIsInstance<WidgetPickerListEntry.AppHeader>().size,
        )
        assertEquals(
            model.entries.indexOfFirst {
                it is WidgetPickerListEntry.LetterHeader && it.letter == "A"
            },
            model.firstIndexFor("A"),
        )
    }

    @Test
    fun `duplicate groups and providers do not repeat list keys`() {
        val duplicate = group(
            label = "Apple",
            packageName = "com.example.apple",
            providerClasses = listOf("com.example.Widget", "com.example.Widget"),
        )
        val model = widgetPickerListModel(
            groups = listOf(duplicate, duplicate),
            suggestions = listOf(duplicate, duplicate),
            expandedKeys = setOf(duplicate.pickerGroupKey()),
            locale = Locale.GERMAN,
        )

        // One suggested block plus one letter block, each with one app row and one provider row.
        assertEquals(2, model.entries.filterIsInstance<WidgetPickerListEntry.AppHeader>().size)
        assertEquals(2, model.entries.filterIsInstance<WidgetPickerListEntry.Provider>().size)
    }

    private fun group(
        label: String,
        packageName: String,
        providerClasses: List<String> = emptyList(),
    ): WidgetProviderGroup {
        val profile = Process.myUserHandle()
        return WidgetProviderGroup(
            appLabel = label,
            packageName = packageName,
            profile = profile,
            profileKind = WidgetProfileKind.Personal,
            providers = providerClasses.map { className ->
                val info = AppWidgetProviderInfo().apply {
                    provider = ComponentName(packageName, className)
                }
                WidgetProviderItem(
                    selection = ProviderSelection(info, profile, label, heightDp = 100),
                    sizeHint = WidgetSizeHint.Cells(2, 2),
                )
            },
        )
    }
}
