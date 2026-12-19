package dev.sebesta.dastlauncher.data.search.contacts

import kotlinx.coroutines.flow.Flow

internal interface ContactSource {
    fun read(): List<ContactRecord>

    val changes: Flow<Unit>
}
