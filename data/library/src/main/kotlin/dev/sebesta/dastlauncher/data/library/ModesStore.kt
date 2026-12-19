package dev.sebesta.dastlauncher.data.library

import androidx.room3.withWriteTransaction
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModeStorage
import dev.sebesta.dastlauncher.core.model.RestoredModes
import dev.sebesta.dastlauncher.core.model.StoredModes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * The modes the user made, in their order. The manual override is a scalar
 * and lives in the settings DataStore (`modes_manual_id`, not
 * backup-eligible), so this store carries modes only; callers combine the
 * two and let the codec drop a dangling override.
 *
 * Writes replace the whole set in one transaction through the codec:
 * sanitised, capped, Private Space dropped before a row exists. A crash
 * mid-edit leaves the previous modes, never a half-written list.
 */
interface ModesStore {
    val modes: Flow<List<LauncherMode>>

    /** Replaces all modes with the codec-sanitised form of [next]; returns what was actually stored. */
    suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode>
}

internal class RoomModesStore(
    private val database: LibraryDatabase,
) : ModesStore {
    override val modes: Flow<List<LauncherMode>> = combine(
        database.modeDao().observeModes(),
        database.modeDao().observeEntries(),
    ) { modes, entries ->
        LauncherModeStorage.unflatten(
            StoredModes(
                modes = modes.map(ModeEntity::toRecord),
                entries = entries.mapNotNull(ModeEntryEntity::toRecordOrNull),
            ),
        ).modes
    }

    override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> {
        val stored = LauncherModeStorage.flatten(next)
        database.withWriteTransaction {
            val dao = database.modeDao()
            dao.deleteAllEntries()
            dao.deleteAllModes()
            if (stored.modes.isNotEmpty()) dao.insertModes(stored.modes.map { it.toEntity() })
            if (stored.entries.isNotEmpty()) dao.insertEntries(stored.entries.map { it.toEntity() })
        }
        return LauncherModeStorage.unflatten(stored).modes
    }
}

/** Modes plus the manual override, resolved together; a dangling override reads as automatic. */
fun Flow<List<LauncherMode>>.withManualOverride(manualModeId: Flow<String?>): Flow<RestoredModes> =
    combine(manualModeId) { modes, manual ->
        RestoredModes(
            modes = modes,
            manualModeId = manual?.takeIf { id -> modes.any { it.id == id } },
        )
    }

/**
 * An in-memory [ModesStore] with the same codec boundary as the Room one,
 * for previews and tests that must not touch the user's file. It stores
 * codec records, not modes, so its read path drops exactly what Room's
 * would.
 */
class InMemoryModesStore(initial: List<LauncherMode> = emptyList()) : ModesStore {
    private val stored = MutableStateFlow(LauncherModeStorage.flatten(initial))

    override val modes: Flow<List<LauncherMode>> =
        stored.map { LauncherModeStorage.unflatten(it).modes }

    override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> {
        val flattened = LauncherModeStorage.flatten(next)
        stored.update { flattened }
        return LauncherModeStorage.unflatten(flattened).modes
    }
}
