package dev.sebesta.dastlauncher.feature.widgets.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@Suppress("TooManyFunctions")
interface WidgetPlacementStore {
    fun observeHomeInline(): Flow<WidgetPlacement?>

    fun observeHomeInlineList(): Flow<List<WidgetPlacement>> = observeHomeInline().map { listOfNotNull(it) }

    fun observePopupWidgets(): Flow<List<WidgetPlacement>> = flowOf(emptyList())

    suspend fun list(): List<WidgetPlacement>

    suspend fun get(uuid: String): WidgetPlacement?

    suspend fun save(placement: WidgetPlacement)

    suspend fun commit(uuid: String): WidgetCommit?

    suspend fun commitIncremental(uuid: String, replaceTargetUuid: String?): WidgetCommit? = commit(uuid)

    suspend fun resize(uuid: String, heightDp: Int)

    suspend fun rebind(uuid: String, appWidgetId: Int?) {
        get(uuid)?.let { save(it.copy(appWidgetId = appWidgetId)) }
    }

    suspend fun setFullWidth(uuid: String, fullWidth: Boolean) = Unit

    suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean) = Unit

    suspend fun setReplacesClock(uuid: String, replacesClock: Boolean) = Unit

    suspend fun moveOrder(uuid: String, delta: Int) = Unit

    fun observeStacks(): Flow<List<WidgetStackRecord>> = flowOf(emptyList())

    suspend fun stacks(): List<WidgetStackRecord> = emptyList()

    suspend fun stackTogether(anchorUuid: String, uuid: String): Boolean = false

    suspend fun moveInStack(uuid: String, delta: Int): Boolean = false

    suspend fun removeFromStack(uuid: String): Boolean = false

    suspend fun selectStackPage(stackId: String, page: Int) = Unit

    suspend fun createStack(memberUuids: List<String>, activeIndex: Int = 0): String? = null

    suspend fun delete(uuid: String)
}
