package dev.sebesta.dastlauncher.data.widgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetBackupTextTest {
    @Test
    fun roundTripsTheFieldsABackupCanEmbed() {
        val page = sample()
        val home = sample(surface = WidgetSurface.HomeInline).copy(stackId = null, stackOrder = null)
        val sheet = sample(surface = WidgetSurface.AppSheet)
        val work = sample(WidgetProfileKind.Work)

        val restored = WidgetBackupText.decode(WidgetBackupText.encode(listOf(page, home, sheet, work)))

        assertEquals(listOf(page, home, sheet, work), restored)
    }

    @Test
    fun writesTheSpecFieldNamesAndNoDeviceIds() {
        val encoded = WidgetBackupText.encode(listOf(sample(), sample(WidgetProfileKind.PrivateSpace, VAULT_PACKAGE)))

        assertEquals(expectedWeatherText(), encoded)
        assertTrue(encoded.lines().none { line -> FORBIDDEN_KEYS.any { line.substringBefore('=') == it } })
        assertFalse(encoded.contains(VAULT_PACKAGE))
        assertTrue(encoded.lines().none { it == "profileKind=private" })
    }

    @Test
    fun skipsPrivateInvalidAndUnknownFields() {
        val text = """
            dastlauncher-widget-record 2
            record
            providerPackage=$WEATHER_PACKAGE
            providerClass=$WEATHER_CLASS
            profileKind=personal
            surface=widget_page
            hostAppKey=
            stackId=$STACK_ID
            stackOrder=$STACK_ORDER
            heightDp=$WEATHER_HEIGHT_DP
            savedLabel=Weather
            appWidgetId=7
            profileSerial=4
            isPendingConfig=true
            futureField=later
            record
            providerPackage=$VAULT_PACKAGE
            providerClass=$WEATHER_CLASS
            profileKind=private
            surface=home_inline
            heightDp=$WEATHER_HEIGHT_DP
            savedLabel=Vault
            record
            providerPackage=com.example.broken
            providerClass=$WEATHER_CLASS
            profileKind=clone
            surface=widget_page
            heightDp=$WEATHER_HEIGHT_DP
            savedLabel=Broken
            record
            providerPackage=com.example.sheet
            providerClass=$WEATHER_CLASS
            profileKind=personal
            surface=app_sheet
            hostAppKey=$HOST_APP_KEY
            stackId=$STACK_ID
            stackOrder=$STACK_ORDER
            heightDp=$WEATHER_HEIGHT_DP
            savedLabel=Sheet
        """.trimIndent() + "\n"

        assertEquals(listOf(sample()), WidgetBackupText.decode(text))
        assertEquals(emptyList<SavedWidgetRecord>(), WidgetBackupText.decode("not-a-widget-file 1\n"))
        assertEquals(emptyList<SavedWidgetRecord>(), WidgetBackupText.encode(emptyList()).let(WidgetBackupText::decode))
    }

    @Test
    fun fillsScreenRoundTripsAndAFileWithoutTheFieldStaysInline() {
        val filling = sample().copy(fillsScreen = true)
        val encoded = WidgetBackupText.encode(listOf(filling))

        assertTrue(encoded.lines().any { it == "fillsScreen=true" })
        assertEquals(listOf(filling), WidgetBackupText.decode(encoded))
        assertEquals(false, sample().fillsScreen)
        assertEquals(
            listOf(sample()),
            WidgetBackupText.decode(expectedWeatherText().replace("fillsScreen=false\n", "")),
        )
    }

    @Test
    fun escapesLabelsSoTheRecordStaysOneFieldPerLine() {
        val label = "Weather\nToday = now \\ ok"
        val record = sample().copy(savedLabel = label)
        val encoded = WidgetBackupText.encode(listOf(record))

        val labelLine = encoded.lines().single { it.startsWith("savedLabel=") }
        val expectedLine = """savedLabel=Weather\nToday = now \\ ok"""
        assertEquals(expectedLine, labelLine)
        assertEquals(listOf(record), WidgetBackupText.decode(encoded))
    }

    private fun expectedWeatherText(): String = """
        dastlauncher-widget-record 1
        record
        providerPackage=$WEATHER_PACKAGE
        providerClass=$WEATHER_CLASS
        profileKind=personal
        surface=widget_page
        hostAppKey=
        stackId=$STACK_ID
        stackOrder=$STACK_ORDER
        heightDp=$WEATHER_HEIGHT_DP
        savedLabel=Weather
        fillsScreen=false
    """.trimIndent() + "\n"
}
