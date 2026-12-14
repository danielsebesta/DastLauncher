package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.IconChoice
import dev.sebesta.dastlauncher.feature.apppopup.IconPickerModel
import dev.sebesta.dastlauncher.feature.apppopup.IconSelection
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.asMonogram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.sebesta.dastlauncher.data.icons.R as IconsR

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h1200dp-xxhdpi")
class IconPickerPageTest {
    @get:Rule
    val compose = createComposeRule()

    private val chosen = mutableListOf<IconChoice>()
    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()

    @Test
    fun listsSystemPacksAndSymbolsAndMarksTheCurrentChoice() {
        show(IconSelection.Symbol("home"))

        compose.onNodeWithText(context.getString(R.string.apppopup_icon_system)).assertExists()
        compose.onNodeWithText("Sample icons").assertExists()
        compose.onNodeWithText("Themed icons").assertExists()
        compose.onNodeWithContentDescription(context.getString(IconsR.string.material_symbol_home)).assertIsSelected()
        compose.onNodeWithContentDescription(context.getString(IconsR.string.material_symbol_star)).assertExists()
    }

    @Test
    fun choosingAPackASymbolOrSystemReportsThatChoice() {
        show(IconSelection.System)

        compose.onNodeWithText("Sample icons").performClick()
        compose.onNodeWithContentDescription(context.getString(IconsR.string.material_symbol_star)).performClick()
        compose.onNodeWithText(context.getString(R.string.apppopup_icon_system)).performClick()

        assertEquals(
            listOf(
                IconChoice.Pack("example.pack", "inbox", themed = false),
                IconChoice.Symbol("star"),
                IconChoice.System,
            ),
            chosen,
        )
    }

    @Test
    fun monogramTextKeepsOneOrTwoLetters() {
        assertEquals("A", "a".asMonogram())
        assertEquals("AB", " ab ".asMonogram())
        assertNull("abc".asMonogram())
        assertNull("a1".asMonogram())
        assertNull("".asMonogram())
    }

    private fun show(selection: IconSelection) {
        chosen.clear()
        compose.setContent {
            DastLauncherTheme {
                IconPickerPage(
                    model = IconPickerModel(
                        selection = selection,
                        packs = listOf(
                            IconPickerModel.Pack(
                                "example.pack",
                                "Sample icons",
                                themed = false,
                                drawableName = "inbox",
                            ),
                            IconPickerModel.Pack(
                                "example.themed",
                                "Themed icons",
                                themed = true,
                                drawableName = "glyph",
                            ),
                        ),
                        monogram = "M",
                    ),
                    onChoose = { chosen += it },
                    onCancel = {},
                )
            }
        }
    }
}
