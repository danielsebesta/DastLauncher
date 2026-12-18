package dev.sebesta.dastlauncher.data.search.typed

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TypedValueDetectorTest {
    private fun kind(text: String): String? = when (TypedValueDetector.detect(text)) {
        is TypedValue.PhoneNumber -> "phone"
        is TypedValue.EmailAddress -> "email"
        is TypedValue.Url -> "url"
        null -> null
    }

    @Test
    fun `phone numbers with seven digits or a plus are never calculations`() {
        listOf("777-123-456", "+420 777 123 456", "777 123 456", "(777) 123-456", "+1-2-3", "+420777123456")
            .forEach {
                assertEquals("'$it'", "phone", kind(it))
                assertTrue(TypedValueDetector.isPhoneNumber(it))
            }
    }

    @Test
    fun `fewer than seven digits is a calculation when it has a hyphen and a phone number otherwise`() {
        assertNull(kind("100-50"))
        assertFalse(TypedValueDetector.isPhoneNumber("100-50"))
        assertEquals("phone", kind("112"))
        assertEquals("phone", kind("158"))
        assertEquals("phone", kind("(112)"))
        assertNull(kind("12"))
        assertNull(kind("1234567890123456"))
        assertNull(kind("77 + 12"))
    }

    @Test
    fun `phone chips are call then message then add contact and never dial`() {
        val value = TypedValueDetector.detect("+420 777 123 456")!!
        assertEquals(listOf(TypedAction.Call, TypedAction.Message, TypedAction.AddContact), value.actions)
    }

    @Test
    fun `email addresses`() {
        assertEquals("email", kind("jan.novak@example.cz"))
        assertEquals("email", kind("a+b@sub.example.com"))
        assertEquals("email", kind("žaba@příklad.cz"))
        assertNull(kind("jan@"))
        assertNull(kind("@example.cz"))
        assertNull(kind("jan@example"))
        assertNull(kind("jan novak@example.cz"))
        assertEquals(
            listOf(TypedAction.Email, TypedAction.AddContact),
            TypedValueDetector.detect("a@b.cz")!!.actions,
        )
    }

    @Test
    fun `urls with and without a scheme`() {
        assertEquals("https://ahoj.cz", (TypedValueDetector.detect("ahoj.cz") as TypedValue.Url).url)
        assertEquals(TypedValue.Url("https://example.com/a/b?c=d"), TypedValueDetector.detect("example.com/a/b?c=d"))
        assertEquals("http://example.com", (TypedValueDetector.detect("http://example.com") as TypedValue.Url).url)
        assertEquals(TypedValue.Url("https://sub.example.co.uk"), TypedValueDetector.detect("sub.example.co.uk"))
        assertEquals("url", kind("HTTPS://Example.com/x"))
        assertEquals("url", kind("seznam.cz"))
        assertEquals(listOf(TypedAction.Open), TypedValueDetector.detect("ahoj.cz")!!.actions)
    }

    @Test
    fun `things that are not urls`() {
        assertNull(kind("3.14"))
        assertNull(kind("1.5"))
        assertNull(kind("e.g"))
        assertNull(kind("hello"))
        assertNull(kind("hello world.cz"))
        assertNull(kind("ahoj."))
        assertNull(kind(".cz"))
        assertNull(kind("a.b"))
        assertNull(kind("ahoj.cz extra"))
        assertNull(kind("-ahoj.cz"))
        assertNull(kind(""))
    }

    @Test
    fun `a long pasted text is no typed value and does not crash`() {
        assertNull(TypedValueDetector.detect("a.".repeat(5_000) + "1"))
        assertNull(TypedValueDetector.detect("https://" + "a.".repeat(5_000) + "com"))
    }
}
