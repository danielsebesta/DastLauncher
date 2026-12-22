package dev.sebesta.dastlauncher.feature.glance.steps

internal interface StepsSource {
    suspend fun access(): StepsAccess

    suspend fun today(): DailySteps?

    companion object {
        const val PERMISSION = "android.permission.health.READ_STEPS"
    }
}
