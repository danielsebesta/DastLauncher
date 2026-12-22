package dev.sebesta.dastlauncher.feature.glance.steps

internal class FakeStepsSource(
    var access: StepsAccess = StepsAccess.Unavailable,
    var steps: DailySteps? = null,
) : StepsSource {
    var reads = 0

    override suspend fun access(): StepsAccess = access

    override suspend fun today(): DailySteps? {
        reads += 1
        return steps
    }
}
