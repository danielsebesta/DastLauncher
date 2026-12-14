package dev.sebesta.dastlauncher.core.datastore.internal

import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import javax.inject.Inject

/**
 * Every [ResettableStore] the app registered, reset as one step.
 *
 * Stores are collected through a Hilt multibinding, so a module registers its own store and this class never names
 * one. A failing store does not stop the others: all are attempted, then the failure is thrown so the guard does not
 * record a clean install while another install's data may remain.
 */
internal class InstallResetRegistry @Inject constructor(
    stores: Set<@JvmSuppressWildcards ResettableStore>,
) {
    private val stores: List<ResettableStore> = stores.sortedBy { it.name }

    init {
        val duplicates = this.stores.groupBy { it.name }.filterValues { it.size > 1 }.keys
        require(duplicates.isEmpty()) { "Two stores are registered under the same name: $duplicates" }
    }

    val names: List<String>
        get() = stores.map { it.name }

    suspend fun resetAll() {
        reset(stores)
    }

    /**
     * Resets only the stores whose [ResettableStore.name] is in [names]. Unknown names are ignored so a settings-
     * defaults reset can name the section-4 stores without touching the library or usage (rule 41).
     */
    suspend fun resetNamed(names: Set<String>) {
        reset(stores.filter { it.name in names })
    }

    private suspend fun reset(targets: List<ResettableStore>) {
        val failures = targets.mapNotNull { store ->
            runCatching { store.reset() }.exceptionOrNull()?.let { store.name to it }
        }
        if (failures.isNotEmpty()) {
            val error = IllegalStateException("Could not reset the stores: ${failures.map { it.first }}")
            failures.forEach { error.addSuppressed(it.second) }
            throw error
        }
    }
}
