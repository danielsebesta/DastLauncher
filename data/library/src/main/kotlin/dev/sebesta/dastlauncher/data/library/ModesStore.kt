package dev.sebesta.dastlauncher.data.library

import androidx.room3.withWriteTransaction
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModeStorage
import dev.sebesta.dastlauncher.core.model.RestoredModes
import dev.sebesta.dastlauncher.core.model.StoredModes
import dev.sebesta.dastlauncher.core.model.selectedManualModeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

interface ModesStore {
    val modes: Flow<List<LauncherMode>>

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

fun Flow<List<LauncherMode>>.withManualOverride(manualModeId: Flow<String?>): Flow<RestoredModes> =
    combine(manualModeId) { modes, manual ->
        RestoredModes(
            modes = modes,
            manualModeId = selectedManualModeId(modes, manual),
        )
    }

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
