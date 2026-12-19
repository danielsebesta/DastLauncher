package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.contacts.AndroidContactsPermission
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Singleton

internal class ContactsPermissionScopeTest {
    @Test
    fun `the contacts permission binding is scoped so a grant reaches the provider`() {
        val binding = SearchModule::class.java.declaredMethods.single { it.name == "contactsPermission" }

        assertTrue(
            "the binding for ${AndroidContactsPermission::class.simpleName} must be @Singleton",
            binding.isAnnotationPresent(Singleton::class.java),
        )
    }
}
