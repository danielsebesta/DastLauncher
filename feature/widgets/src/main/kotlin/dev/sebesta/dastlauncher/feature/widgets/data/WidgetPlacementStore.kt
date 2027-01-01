package dev.sebesta.dastlauncher.feature.widgets.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Suppress("TooManyFunctions")
interface WidgetPlacementStore {
    fun observeHomeInline(): Flow<WidgetPlacement?>

    fun observeHomeInlineList(): Flow<List<WidgetPlacement>> = observeHomeInline().map { listOfNotNull(it) }

    fun observePopupWidgets(): Flow<List<WidgetPlacement>>

    suspend fun list(): List<WidgetPlacement>

    suspend fun get(uuid: String): WidgetPlacement?

    suspend fun save(placement: WidgetPlacement)

    suspend fun commit(uuid: String): WidgetCommit?

    suspend fun commitIncremental(uuid: String, replaceTargetUuid: String?): WidgetCommit? = commit(uuid)

    suspend fun resize(uuid: String, heightDp: Int)

    suspend fun rebind(uuid: String, appWidgetId: Int?) {
        get(uuid)?.let { save(it.copy(appWidgetId = appWidgetId)) }
    }

    suspend fun setFullWidth(uuid: String, fullWidth: Boolean)

    suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean)

    suspend fun setReplacesClock(uuid: String, replacesClock: Boolean)

    suspend fun moveOrder(uuid: String, delta: Int)

    fun observeStacks(): Flow<List<WidgetStackRecord>>

    suspend fun stacks(): List<WidgetStackRecord>

    suspend fun stackTogether(anchorUuid: String, uuid: String): Boolean

    suspend fun moveInStack(uuid: String, delta: Int): Boolean

    suspend fun removeFromStack(uuid: String): Boolean

    suspend fun selectStackPage(stackId: String, page: Int)

    suspend fun createStack(memberUuids: List<String>, activeIndex: Int = 0): String?

    suspend fun delete(uuid: String)
}
