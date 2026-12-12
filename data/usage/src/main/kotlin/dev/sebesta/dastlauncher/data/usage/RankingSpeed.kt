package dev.sebesta.dastlauncher.data.usage

/** Setting "Ranking adapts": how quickly past use fades. [Off] records nothing. */
enum class RankingSpeed(val halfLifeDays: Int?) {
    Off(null),
    Slowly(SLOW_HALF_LIFE_DAYS),
    Normal(NORMAL_HALF_LIFE_DAYS),
    Quickly(QUICK_HALF_LIFE_DAYS),
}

private const val SLOW_HALF_LIFE_DAYS = 30
private const val NORMAL_HALF_LIFE_DAYS = 14
private const val QUICK_HALF_LIFE_DAYS = 4
