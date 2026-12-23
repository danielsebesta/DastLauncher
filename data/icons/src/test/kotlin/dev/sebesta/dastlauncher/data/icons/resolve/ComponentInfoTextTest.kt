package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ComponentInfoTextTest {
    @Test
    fun `components, generic keys and components with a key are well formed`() {
        listOf(
            "ComponentInfo{com.mail/com.mail.Main}",
            "ComponentInfo{com.mail/.Main}",
            "ComponentInfo{com.mail/com.mail.Main}:EMAIL",
            ":CAMERA",
            ":NOTES_2",
        ).forEach { assertTrue(it, ComponentInfoText.isWellFormed(it)) }
    }

    @Test
    fun `anything else is not`() {
        listOf(
            "",
            ":",
            ":camera",
            "com.mail/com.mail.Main",
            "ComponentInfo{com.mail}",
            "ComponentInfo{/com.mail.Main}",
            "ComponentInfo{com.mail/}",
            "ComponentInfo{com.mail/com.mail.Main",
            "ComponentInfo{com.mail/com.{mail}.Main}",
            "ComponentInfo{com.mail/com.mail.Main}}",
            "ComponentInfo{com.mail/com.mail.Main} extra",
        ).forEach { assertFalse(it, ComponentInfoText.isWellFormed(it)) }
    }

    @Test
    fun `a component is read with its class completed and clock tokens left out`() {
        val mail = ParsedComponent("com.mail", "com.mail.Main")

        assertEquals(mail, ComponentInfoParser.parse("ComponentInfo{com.mail/com.mail.Main}"))
        assertEquals(mail, ComponentInfoParser.parse("ComponentInfo{ com.mail / .Main }"))
        assertEquals(mail, ComponentInfoParser.parse("ComponentInfo{com.mail/com.mail.Main:12:am}"))
        assertEquals(mail, ComponentInfoParser.parse("ComponentInfo{com.mail/com.mail.Main}:EMAIL"))
    }

    @Test
    fun `a broken component is not read`() {
        listOf("", ":CAMERA", "ComponentInfo{com.mail}", "ComponentInfo{/Main}", "ComponentInfo{com.mail/}", "{a/b}")
            .forEach { assertNull(it, ComponentInfoParser.parse(it)) }
    }
}
