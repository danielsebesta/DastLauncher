package dev.sebesta.dastlauncher.data.notifications

data class CompanionBattery(val deviceName: String, val percent: Int) {
    override fun toString(): String = "CompanionBattery(nameChars=${deviceName.length}, percent=$percent)"
}
