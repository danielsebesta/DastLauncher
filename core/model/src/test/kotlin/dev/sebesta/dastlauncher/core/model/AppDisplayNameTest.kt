package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDisplayNameTest {
    @Test
    fun `a real label is kept as it is, without surrounding space`() {
        assertEquals("Instagram", AppDisplayName.of("  Instagram ", "com.instagram.android"))
        assertEquals("FM Radio", AppDisplayName.of("FM Radio", "com.miui.fm"))
    }

    @Test
    fun `an application class name never shows as the name`() {
        assertEquals(
            "Dastlauncher",
            AppDisplayName.of(
                "dev.sebesta.dastlauncher.DastLauncherApplication",
                "dev.sebesta.dastlauncher",
                "dev.sebesta.dastlauncher.DastLauncherApplication",
            ),
        )
    }

    @Test
    fun `a bare package name or no label becomes a readable name`() {
        assertEquals("Essentials", AppDisplayName.of("com.sameerasw.essentials", "com.sameerasw.essentials"))
        assertEquals("Essentials", AppDisplayName.of(null, "com.sameerasw.essentials"))
        assertEquals("Essentials", AppDisplayName.of("", "com.sameerasw.essentials"))
    }

    @Test
    fun `generic package parts are skipped and camel case is split`() {
        assertEquals("Dastlauncher", AppDisplayName.fromPackage("dev.sebesta.dastlauncher.debug"))
        assertEquals("Rapid RAW", AppDisplayName.fromPackage("io.github.CyberTimon.RapidRAW"))
        assertEquals("Instagram", AppDisplayName.fromPackage("com.instagram.android"))
        assertEquals("Edoklady", AppDisplayName.fromPackage("cz.gov.edoklady"))
    }

    @Test
    fun `a dotted label that is not the package's own stays`() {
        assertEquals("Mail.ru", AppDisplayName.of("Mail.ru", "ru.mail.mailapp"))
    }
}
