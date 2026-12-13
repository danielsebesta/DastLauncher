package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.withWriteTransaction
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomWidgetPlacementStore(private val database: WidgetDatabase) : WidgetPlacementStore {
    private val dao get() = database.placements()

    override fun observeHomeInline(): Flow<WidgetPlacement?> =
        dao.observeCommitted(WidgetSurface.HomeInline.stored()).map { it?.toPlacement() }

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
            val committed = pending.copy(isPendingConfig = false)
            dao.upsert(committed)
            WidgetCommit(committed.toPlacement(), replaced.map { it.toPlacement() })
        }
    }

    override suspend fun resize(uuid: String, heightDp: Int) = dao.updateHeight(uuid, heightDp)

    override suspend fun delete(uuid: String) = dao.delete(uuid)
}
