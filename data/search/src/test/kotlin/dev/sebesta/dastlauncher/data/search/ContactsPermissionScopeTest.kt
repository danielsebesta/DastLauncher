package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.contacts.AndroidContactsPermission
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.inject.Singleton

/**
 * The contacts banner is what asks for `READ_CONTACTS`, and [ContactsProvider] observes the same [ContactsPermission]
 * to start reading. Unscoped, the banner and the provider each got their own instance, so granting the permission
 * from search flipped the banner's state and left the provider on `false`: contacts stayed empty until the process
 * restarted.
 *
 * The graph is what fixes this, so the assertion is on the binding rather than on behaviour a fake permission cannot
 * exercise.
 */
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
