package dev.sebesta.dastlauncher.data.search.contacts

import kotlinx.coroutines.flow.Flow

/** Reads contacts into memory. Nothing read here is ever written to disk (rule 68). */
internal interface ContactSource {
    /** Every contact that has a name, read on the caller's dispatcher. */
    fun read(): List<ContactRecord>

    /** Emits when the contacts change while search is open, so the next run matches the new names (rule 71). */
    val changes: Flow<Unit>
}
