package dev.sebesta.dastlauncher.core.datastore.internal

import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.StoredDataCheck
import javax.inject.Inject

internal class InstallResetRegistry @Inject constructor(
    stores: Set<@JvmSuppressWildcards ResettableStore>,
) : StoredDataCheck {
    private val stores: List<ResettableStore> = stores.sortedBy { it.name }

    init {
        val duplicates = this.stores.groupBy { it.name }.filterValues { it.size > 1 }.keys
        require(duplicates.isEmpty()) { "Two stores are registered under the same name: $duplicates" }
    }

    val names: List<String>
        get() = stores.map { it.name }

    override suspend fun requireReadable() = stores.forEach { it.requireReadable() }

    suspend fun resetAll() {
        reset(stores)
    }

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
