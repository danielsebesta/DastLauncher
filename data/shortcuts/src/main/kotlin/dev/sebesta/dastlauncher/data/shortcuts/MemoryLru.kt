package dev.sebesta.dastlauncher.data.shortcuts

internal class MemoryLru<K : Any, V : Any>(private val budget: Int, private val sizeOf: (V) -> Int) {
    private val entries = LinkedHashMap<K, V>(INITIAL_CAPACITY, LOAD_FACTOR, true)
    private var size = 0

    @Synchronized
    operator fun get(key: K): V? = entries[key]

    @Synchronized
    fun put(key: K, value: V) {
        entries.put(key, value)?.let { size -= sizeOf(it) }
        size += sizeOf(value)
        val oldest = entries.entries.iterator()
        while (size > budget && oldest.hasNext()) {
            val eldest = oldest.next()
            size -= sizeOf(eldest.value)
            oldest.remove()
        }
    }

    @Synchronized
    fun removeIf(predicate: (K) -> Boolean) {
        val all = entries.entries.iterator()
        while (all.hasNext()) {
            val entry = all.next()
            if (predicate(entry.key)) {
                size -= sizeOf(entry.value)
                all.remove()
            }
        }
    }

    private companion object {
        const val INITIAL_CAPACITY = 16
        const val LOAD_FACTOR = 0.75f
    }
}
