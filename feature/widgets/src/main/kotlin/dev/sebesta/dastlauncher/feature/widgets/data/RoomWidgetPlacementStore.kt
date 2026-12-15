package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.withWriteTransaction
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Suppress("TooManyFunctions")
internal class RoomWidgetPlacementStore(private val database: WidgetDatabase) : WidgetPlacementStore {
    private val dao get() = database.placements()

    override fun observeHomeInline(): Flow<WidgetPlacement?> =
        dao.observeCommitted(WidgetSurface.HomeInline.stored()).map { it?.toPlacement() }

    override fun observeHomeInlineList(): Flow<List<WidgetPlacement>> =
        dao.observeCommittedList(WidgetSurface.HomeInline.stored()).map { list -> list.map { it.toPlacement() } }

    override suspend fun list(): List<WidgetPlacement> = dao.list().map { it.toPlacement() }

    override suspend fun get(uuid: String): WidgetPlacement? = dao.get(uuid)?.toPlacement()

    override suspend fun save(placement: WidgetPlacement) = dao.upsert(placement.toEntity())

    override suspend fun commit(uuid: String): WidgetCommit? = database.withWriteTransaction {
        val pending = dao.get(uuid)?.takeIf { it.isPendingConfig }
        if (pending == null) {
            null
        } else {
            val replaced = dao.committed(pending.surface)
            replaced.forEach { dao.delete(it.uuid) }
            val committed = pending.copy(isPendingConfig = false, sortOrder = 0)
            dao.upsert(committed)
            WidgetCommit(committed.toPlacement(), replaced.map { it.toPlacement() })
        }
    }

    override suspend fun commitIncremental(uuid: String, replaceTargetUuid: String?): WidgetCommit? =
        database.withWriteTransaction {
            val pending = dao.get(uuid)?.takeIf { it.isPendingConfig } ?: return@withWriteTransaction null
            val existing = dao.committed(pending.surface)
            val target = replaceTargetUuid?.let { id -> existing.firstOrNull { it.uuid == id } }
            val fallbackOrder = (existing.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val nextOrder = target?.sortOrder ?: fallbackOrder
            if (target != null) dao.delete(target.uuid)
            val committed = pending.copy(isPendingConfig = false, sortOrder = nextOrder)
            dao.upsert(committed)
            WidgetCommit(committed.toPlacement(), listOfNotNull(target?.toPlacement()))
        }

    override suspend fun resize(uuid: String, heightDp: Int) = dao.updateHeight(uuid, heightDp)

    override suspend fun setFullWidth(uuid: String, fullWidth: Boolean) = dao.updateFullWidth(uuid, fullWidth)

    override suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean) {
        database.withWriteTransaction {
            if (dao.get(uuid) == null) return@withWriteTransaction
            if (fillsScreen) {
                dao.list().filter { it.uuid != uuid && it.fillsScreen }.forEach { other ->
                    dao.updateFillsScreen(other.uuid, false)
                }
            }
            dao.updateFillsScreen(uuid, fillsScreen)
        }
    }

    override suspend fun setReplacesClock(uuid: String, replacesClock: Boolean) {
        database.withWriteTransaction {
            if (dao.get(uuid) == null) return@withWriteTransaction
            if (replacesClock) {
                dao.list().filter { it.uuid != uuid && it.replacesClock }.forEach { other ->
                    dao.updateReplacesClock(other.uuid, false)
                }
            }
            dao.updateReplacesClock(uuid, replacesClock)
        }
    }

    override suspend fun moveOrder(uuid: String, delta: Int) {
        if (delta == 0) return
        database.withWriteTransaction {
            val target = dao.get(uuid)?.takeIf { !it.isPendingConfig } ?: return@withWriteTransaction
            val items = dao.committed(target.surface).toMutableList()
            val index = items.indexOfFirst { it.uuid == uuid }
            val swapIndex = index + delta
            if (index < 0 || swapIndex !in items.indices) return@withWriteTransaction
            val moved = items[index]
            items[index] = items[swapIndex]
            items[swapIndex] = moved
            items.forEachIndexed { order, entity ->
                if (entity.sortOrder != order) dao.updateSortOrder(entity.uuid, order)
            }
        }
    }

    override suspend fun delete(uuid: String) = dao.delete(uuid)
}
