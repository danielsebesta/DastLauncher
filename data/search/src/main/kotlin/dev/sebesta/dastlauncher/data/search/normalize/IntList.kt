package dev.sebesta.dastlauncher.data.search.normalize

internal class IntList(capacity: Int = 16) {
    private var values = IntArray(capacity)
    private var size = 0

    fun add(value: Int) {
        if (size == values.size) values = values.copyOf(size * 2)
        values[size++] = value
    }

    fun setLast(value: Int) {
        if (size > 0) values[size - 1] = value
    }

    fun toArray(): IntArray = values.copyOf(size)
}
