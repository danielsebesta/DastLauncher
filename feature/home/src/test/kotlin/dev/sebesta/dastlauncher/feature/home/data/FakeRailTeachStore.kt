package dev.sebesta.dastlauncher.feature.home.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The rail teach hint's count in memory, for the home tests that follow it (parity O4). */
internal class FakeRailTeachStore(initialTimesShown: Int = 0) : RailTeachStore {
    private val stored = MutableStateFlow(initialTimesShown)

    override val timesShown: StateFlow<Int> = stored

    override fun recordShown() {
        stored.value += 1
    }

    fun setTimesShown(value: Int) {
        stored.value = value
    }
}
