package dev.sebesta.dastlauncher.core.ui.firstframe

class FirstFrameGate {
    private val holders = mutableListOf<FirstFrameHolder>()
    private var opened = false

    val isOpen: Boolean
        get() {
            if (!opened && holders.isNotEmpty() && holders.all { it.ready }) opened = true
            return opened
        }

    fun open() {
        opened = true
    }

    internal fun holder(): FirstFrameHolder = FirstFrameHolder().also(holders::add)
}
