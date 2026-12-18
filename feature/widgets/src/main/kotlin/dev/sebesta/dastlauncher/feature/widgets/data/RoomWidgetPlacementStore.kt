package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.withWriteTransaction
import dev.sebesta.dastlauncher.data.widgets.WidgetStackLimits
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.math.abs

@Suppress("TooManyFunctions")
internal class RoomWidgetPlacementStore(private val database: WidgetDatabase) : WidgetPlacementStore {
    private val dao get() = database.placements()
    private val stackDao get() = database.stacks()

    override fun observeHomeInline(): Flow<WidgetPlacement?> =
        dao.observeCommitted(WidgetSurface.HomeInline.stored(), null).map { it?.toPlacement() }

    override fun observeHomeInlineList(): Flow<List<WidgetPlacement>> =
        dao.observeCommittedList(WidgetSurface.HomeInline.stored(), null).map { list -> list.map { it.toPlacement() } }

    override fun observePopupWidgets(): Flow<List<WidgetPlacement>> =
        dao.observePopupWidgets().map { list -> list.map { it.toPlacement() } }

    override fun observeStacks(): Flow<List<WidgetStackRecord>> =
        combine(stackDao.observeAll(), dao.observeCommittedAll(), ::assembleStacks)

    override suspend fun stacks(): List<WidgetStackRecord> = assembleStacks(stackDao.list(), dao.committedAll())

    override suspend fun list(): List<WidgetPlacement> = dao.list().map { it.toPlacement() }

    override suspend fun get(uuid: String): WidgetPlacement? = dao.get(uuid)?.toPlacement()

    override suspend fun save(placement: WidgetPlacement) = dao.upsert(placement.toEntity())

    override suspend fun commit(uuid: String): WidgetCommit? = database.withWriteTransaction {
        val pending = dao.get(uuid)?.takeIf { it.isPendingConfig }
        if (pending == null) {
            null
        } else {
            val distinctReplaced = dao.committed(pending.surface, pending.hostAppKey).distinctBy { it.uuid }
            distinctReplaced.forEach { dao.delete(it.uuid) }
            if (pending.hostAppKey == null) stackDao.deleteSurface(pending.surface)
            val committed = pending.copy(isPendingConfig = false, sortOrder = 0, stackId = null, stackOrder = 0)
            dao.upsert(committed)
            WidgetCommit(committed.toPlacement(), distinctReplaced.map { it.toPlacement() })
        }
    }

    override suspend fun commitIncremental(uuid: String, replaceTargetUuid: String?): WidgetCommit? =
        database.withWriteTransaction {
            val pending = dao.get(uuid)?.takeIf { it.isPendingConfig } ?: return@withWriteTransaction null
            val existing = dao.committed(pending.surface, pending.hostAppKey)
            val target = replaceTargetUuid?.let { id -> existing.firstOrNull { it.uuid == id } }
            val surfaceStacks = if (pending.hostAppKey == null) {
                stackDao.list().filter { it.surface == pending.surface }
            } else {
                emptyList()
            }
            val fallbackOrder = existing.count { it.stackId == null } + surfaceStacks.size
            val committed = when {
                target == null -> pending.copy(
                    isPendingConfig = false,
                    sortOrder = fallbackOrder,
                    stackId = null,
                    stackOrder = 0,
                )

                target.stackId != null -> {
                    val stackOrder = stackDao.get(target.stackId)?.sortOrder ?: target.sortOrder
                    pending.copy(
                        isPendingConfig = false,
                        sortOrder = stackOrder,
                        stackId = target.stackId,
                        stackOrder = target.stackOrder,
                    )
                }

                else -> pending.copy(
                    isPendingConfig = false,
                    sortOrder = target.sortOrder,
                    stackId = null,
                    stackOrder = 0,
                )
            }
            // A popup holds at most one widget per owner, whatever mode the bind asked for. Every row
            // deleted here is reported as replaced, so the caller frees each one's host widget id
            // instead of leaving it bound until the next orphan sweep.
            val replaced = (if (pending.hostAppKey != null) existing else emptyList()) +
                listOfNotNull(target)
            val distinctReplaced = replaced.distinctBy { it.uuid }
            distinctReplaced.forEach { dao.delete(it.uuid) }
            dao.upsert(committed)
            normalizeSurface(pending.surface, pending.hostAppKey)
            WidgetCommit(committed.toPlacement(), distinctReplaced.map { it.toPlacement() })
        }

    override suspend fun addToStack(uuid: String): Boolean = database.withWriteTransaction {
        val placement = dao.get(uuid)?.takeIf { !it.isPendingConfig } ?: return@withWriteTransaction false
        if (placement.hostAppKey != null || placement.stackId != null) {
            return@withWriteTransaction false
        }
        if (placement.fillsScreen || placement.replacesClock) {
            return@withWriteTransaction false
        }
        val surface = placement.surface
        val committed = dao.committed(surface, placement.hostAppKey)
        val stacks = stackDao.list().filter { it.surface == surface }
        val stackWithRoom = stacks.firstOrNull { stack ->
            committed.count { it.stackId == stack.stackId } < WidgetStackLimits.MAX_WIDGETS
        }
        if (stackWithRoom != null) {
            addToExistingStack(placement, stackWithRoom, committed)
            normalizeSurface(surface, placement.hostAppKey)
            return@withWriteTransaction true
        }

        val partner = committed
            .filter { it.uuid != uuid && it.stackId == null && !it.fillsScreen && !it.replacesClock }
            .minWithOrNull(
                compareBy<WidgetPlacementEntity> { abs(it.sortOrder - placement.sortOrder) }
                    .thenBy { it.sortOrder }
                    .thenBy { it.uuid },
            ) ?: return@withWriteTransaction false
        createPartnerStack(placement, partner, surface)
        normalizeSurface(surface, placement.hostAppKey)
        true
    }

    private suspend fun addToExistingStack(
        placement: WidgetPlacementEntity,
        stack: WidgetStackEntity,
        committed: List<WidgetPlacementEntity>,
    ) {
        val nextPage = committed.filter { it.stackId == stack.stackId }
            .maxOfOrNull { it.stackOrder }
            ?.plus(1) ?: 0
        dao.upsert(
            placement.copy(
                stackId = stack.stackId,
                stackOrder = nextPage,
                sortOrder = stack.sortOrder,
            ),
        )
    }

    private suspend fun createPartnerStack(
        placement: WidgetPlacementEntity,
        partner: WidgetPlacementEntity,
        surface: String,
    ) {
        val stackId = UUID.randomUUID().toString()
        val stackSortOrder = minOf(placement.sortOrder, partner.sortOrder)
        val placementFirst = placement.sortOrder < partner.sortOrder ||
            (placement.sortOrder == partner.sortOrder && placement.uuid < partner.uuid)
        stackDao.upsert(
            WidgetStackEntity(
                stackId = stackId,
                surface = surface,
                sortOrder = stackSortOrder,
                selectedPage = 0,
            ),
        )
        dao.upsert(
            placement.copy(
                stackId = stackId,
                stackOrder = if (placementFirst) 0 else 1,
                sortOrder = stackSortOrder,
            ),
        )
        dao.upsert(
            partner.copy(
                stackId = stackId,
                stackOrder = if (placementFirst) 1 else 0,
                sortOrder = stackSortOrder,
            ),
        )
    }

    override suspend fun removeFromStack(uuid: String): Boolean = database.withWriteTransaction {
        val placement = dao.get(uuid)?.takeIf { !it.isPendingConfig } ?: return@withWriteTransaction false
        detachFromStack(placement)
    }

    override suspend fun selectStackPage(stackId: String, page: Int) {
        database.withWriteTransaction {
            val stack = stackDao.get(stackId) ?: return@withWriteTransaction
            val size = dao.committed(stack.surface, null).count { it.stackId == stackId }
            if (size < MIN_STACK_SIZE) return@withWriteTransaction
            val clamped = page.coerceIn(0, size - 1)
            if (clamped != stack.selectedPage) stackDao.updateSelectedPage(stackId, clamped)
        }
    }

    override suspend fun createStack(memberUuids: List<String>, activeIndex: Int): String? =
        database.withWriteTransaction {
            val requested = memberUuids.distinct().mapNotNull { uuid -> dao.get(uuid)?.takeIf(::canJoinStack) }
            val surface = requested.firstOrNull()?.surface ?: return@withWriteTransaction null
            val members = requested
                .filter { it.surface == surface }
                .take(WidgetStackLimits.MAX_WIDGETS)
            if (members.size < MIN_STACK_SIZE) return@withWriteTransaction null
            val stackId = UUID.randomUUID().toString()
            val sortOrder = members.minOf { it.sortOrder }
            stackDao.upsert(
                WidgetStackEntity(
                    stackId = stackId,
                    surface = surface,
                    sortOrder = sortOrder,
                    selectedPage = activeIndex.coerceIn(0, members.lastIndex),
                ),
            )
            members.forEachIndexed { page, member ->
                dao.upsert(member.copy(stackId = stackId, stackOrder = page, sortOrder = sortOrder))
            }
            normalizeSurface(surface, null)
            stackId
        }

    /** Only a committed home or widget-page widget stacks; a popup, a full-screen one and a clock stand-in do not. */
    private fun canJoinStack(placement: WidgetPlacementEntity): Boolean = !placement.isPendingConfig &&
        placement.hostAppKey == null &&
        !placement.fillsScreen &&
        !placement.replacesClock

    override suspend fun resize(uuid: String, heightDp: Int) = dao.updateHeight(uuid, heightDp)

    override suspend fun setFullWidth(uuid: String, fullWidth: Boolean) {
        database.withWriteTransaction {
            val entity = dao.get(uuid) ?: return@withWriteTransaction
            if (entity.hostAppKey == null) dao.updateFullWidth(uuid, fullWidth)
        }
    }

    override suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean) {
        database.withWriteTransaction {
            val entity = dao.get(uuid) ?: return@withWriteTransaction
            if (entity.hostAppKey != null) return@withWriteTransaction
            if (fillsScreen) entity.stackId?.let { detachFromStack(entity) }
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
            val entity = dao.get(uuid) ?: return@withWriteTransaction
            if (entity.hostAppKey != null) return@withWriteTransaction
            if (replacesClock) entity.stackId?.let { detachFromStack(entity) }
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
            if (target.hostAppKey != null) return@withWriteTransaction
            val items = outerItems(target.surface, target.hostAppKey)
            val index = items.indexOfFirst { item ->
                item.placementUuid == uuid || uuid in item.memberUuids
            }
            val swapIndex = index + delta
            if (index < 0 || swapIndex !in items.indices) return@withWriteTransaction
            val reordered = items.toMutableList().also { list ->
                val moved = list.removeAt(index)
                list.add(swapIndex, moved)
            }
            reordered.forEachIndexed { order, item ->
                item.placementUuid?.let { dao.updateSortOrder(it, order) }
                item.stackId?.let { stackId ->
                    stackDao.updateSortOrder(stackId, order)
                    dao.committed(target.surface, target.hostAppKey)
                        .filter { it.stackId == stackId }
                        .forEach { member -> dao.updateSortOrder(member.uuid, order) }
                }
            }
            normalizeSurface(target.surface, target.hostAppKey)
        }
    }

    override suspend fun delete(uuid: String) {
        database.withWriteTransaction {
            val placement = dao.get(uuid) ?: return@withWriteTransaction
            if (placement.stackId != null) detachFromStack(placement)
            dao.delete(uuid)
        }
    }

    /** Removes [placement] from its stack, keeping page order for the pages that remain. */
    private suspend fun detachFromStack(placement: WidgetPlacementEntity): Boolean {
        val stackId = placement.stackId ?: return false
        val surface = placement.surface
        val stack = stackDao.get(stackId)
        val members = dao.committed(surface, placement.hostAppKey)
            .filter { it.stackId == stackId }
            .sortedBy { it.stackOrder }
        val removedIndex = members.indexOfFirst { it.uuid == placement.uuid }
        if (removedIndex < 0) return false
        val remaining = members.filterNot { it.uuid == placement.uuid }
        if (remaining.size < MIN_STACK_SIZE) {
            members.forEach { member ->
                if (member.uuid != placement.uuid) {
                    dao.upsert(member.copy(stackId = null))
                }
            }
            stackDao.delete(stackId)
        } else {
            val stackSortOrder = stack?.sortOrder ?: members.first().sortOrder
            remaining.forEachIndexed { page, member ->
                dao.upsert(member.copy(stackId = stackId, stackOrder = page, sortOrder = stackSortOrder))
            }
            val endOrder = dao.committed(surface, placement.hostAppKey).size
            dao.upsert(
                placement.copy(stackId = null, stackOrder = 0, sortOrder = endOrder),
            )
            val selected = stack?.selectedPage ?: 0
            val nextPage = when {
                removedIndex < selected -> selected - 1
                selected >= remaining.size -> remaining.lastIndex
                else -> selected
            }.coerceIn(0, remaining.lastIndex)
            if (nextPage != selected) stackDao.updateSelectedPage(stackId, nextPage)
        }
        normalizeSurface(surface, placement.hostAppKey)
        return true
    }

    /** Compacts outer order: unstacked placements and stacks share one sequence per surface and host. */
    private suspend fun normalizeSurface(surface: String, hostAppKey: String?) {
        val placements = dao.committed(surface, hostAppKey).toMutableList()
        val validStacks = pruneInvalidStacks(surface, placements)
        val validStackIds = validStacks.mapTo(HashSet()) { it.stackId }
        placements.forEachIndexed { index, placement ->
            if (placement.stackId != null && placement.stackId !in validStackIds) {
                placements[index] = placement.copy(stackId = null, stackOrder = 0)
            }
        }
        writeOuterOrder(surface, hostAppKey, placements, validStacks)
    }

    /** Drops stacks with fewer than [MIN_STACK_SIZE] members and clamps selectedPage on the rest. */
    private suspend fun pruneInvalidStacks(
        surface: String,
        placements: MutableList<WidgetPlacementEntity>,
    ): List<WidgetStackEntity> {
        val validStacks = mutableListOf<WidgetStackEntity>()
        stackDao.list().filter { it.surface == surface }.forEach { stack ->
            val memberCount = placements.count { it.stackId == stack.stackId }
            if (memberCount < MIN_STACK_SIZE) {
                placements.forEachIndexed { index, placement ->
                    if (placement.stackId == stack.stackId) {
                        placements[index] = placement.copy(stackId = null, stackOrder = 0)
                    }
                }
                stackDao.delete(stack.stackId)
            } else {
                val clamped = stack.selectedPage.coerceIn(0, memberCount - 1)
                if (clamped != stack.selectedPage) stackDao.updateSelectedPage(stack.stackId, clamped)
                validStacks += stack.copy(selectedPage = clamped)
            }
        }
        return validStacks
    }

    private suspend fun writeOuterOrder(
        surface: String,
        hostAppKey: String?,
        placements: List<WidgetPlacementEntity>,
        validStacks: List<WidgetStackEntity>,
    ) {
        val items = buildList {
            placements.forEach { placement ->
                if (placement.stackId == null) {
                    add(
                        OuterItem(
                            placement.sortOrder,
                            placement.stackOrder,
                            placement.uuid,
                            placementUuid = placement.uuid,
                        ),
                    )
                }
            }
            validStacks.forEach { stack ->
                add(OuterItem(stack.sortOrder, 0, stack.stackId, null, stack.stackId))
            }
        }.sortedWith(
            compareBy<OuterItem> { it.sortOrder }.thenBy { it.stackOrder }.thenBy { it.key },
        )
        items.forEachIndexed { order, item ->
            val placementUuid = item.placementUuid
            if (placementUuid != null) {
                dao.committed(surface, hostAppKey).firstOrNull { it.uuid == placementUuid }?.let { current ->
                    if (current.sortOrder != order || current.stackOrder != 0 || current.stackId != null) {
                        dao.upsert(current.copy(sortOrder = order, stackOrder = 0, stackId = null))
                    }
                }
            }
            val stackId = item.stackId
            if (stackId != null) {
                stackDao.updateSortOrder(stackId, order)
                dao.committed(surface, hostAppKey)
                    .filter { it.stackId == stackId }
                    .forEach { member ->
                        if (member.sortOrder != order) dao.upsert(member.copy(sortOrder = order))
                    }
            }
        }
    }

    private suspend fun outerItems(surface: String, hostAppKey: String?): List<OuterItem> {
        val placements = dao.committed(surface, hostAppKey)
        val memberUuidsByStack = placements.filter { it.stackId != null }
            .groupBy({ it.stackId!! }, { it.uuid })
            .mapValues { (_, uuids) -> uuids.toSet() }
        return buildList {
            placements.forEach { placement ->
                if (placement.stackId == null) {
                    add(
                        OuterItem(
                            placement.sortOrder,
                            placement.stackOrder,
                            placement.uuid,
                            placementUuid = placement.uuid,
                        ),
                    )
                }
            }
            stackDao.list().filter { it.surface == surface }.forEach { stack ->
                add(
                    OuterItem(
                        sortOrder = stack.sortOrder,
                        stackOrder = 0,
                        key = stack.stackId,
                        placementUuid = null,
                        stackId = stack.stackId,
                        memberUuids = memberUuidsByStack[stack.stackId].orEmpty(),
                    ),
                )
            }
        }.sortedWith(
            compareBy<OuterItem> { it.sortOrder }.thenBy { it.stackOrder }.thenBy { it.key },
        )
    }

    private fun assembleStacks(
        stackEntities: List<WidgetStackEntity>,
        placements: List<WidgetPlacementEntity>,
    ): List<WidgetStackRecord> {
        val committed = placements.filter { !it.isPendingConfig }
        val membersByStack = committed
            .filter { it.stackId != null }
            .groupBy({ it.stackId!! }, { it })
        return stackEntities.mapNotNull { stack ->
            val members = membersByStack[stack.stackId].orEmpty()
                .sortedWith(compareBy({ it.stackOrder }, { it.sortOrder }, { it.uuid }))
            if (members.size < MIN_STACK_SIZE) {
                null
            } else {
                WidgetStackRecord(
                    id = stack.stackId,
                    surface = stack.surface.toSurface(),
                    sortOrder = stack.sortOrder,
                    selectedPage = stack.selectedPage.coerceIn(0, members.lastIndex),
                    memberUuids = members.map { it.uuid },
                )
            }
        }.sortedWith(compareBy({ it.surface }, { it.sortOrder }, { it.id }))
    }

    private data class OuterItem(
        val sortOrder: Int,
        val stackOrder: Int,
        val key: String,
        val placementUuid: String?,
        val stackId: String? = null,
        val memberUuids: Set<String> = emptySet(),
    )

    private companion object {
        const val MIN_STACK_SIZE = 2
    }
}
