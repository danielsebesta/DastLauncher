package dev.sebesta.dastlauncher.feature.glance.steps

import android.health.connect.AggregateRecordsRequest
import android.health.connect.AggregateRecordsResponse
import android.health.connect.HealthConnectException
import android.health.connect.HealthConnectManager
import android.health.connect.LocalTimeRangeFilter
import android.health.connect.datatypes.DataOrigin
import android.health.connect.datatypes.StepsRecord.STEPS_COUNT_TOTAL
import android.os.Build
import android.os.OutcomeReceiver
import androidx.annotation.RequiresApi
import kotlinx.coroutines.suspendCancellableCoroutine
import java.time.LocalDateTime
import java.util.concurrent.Executor
import kotlin.coroutines.resume

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
internal class HealthConnectReader(private val manager: HealthConnectManager) {
    suspend fun stepsBetween(
        start: LocalDateTime,
        end: LocalDateTime,
        source: String? = null,
    ): StepsTotal? = suspendCancellableCoroutine { waiting ->
        val request = AggregateRecordsRequest
            .Builder<Long>(LocalTimeRangeFilter.Builder().setStartTime(start).setEndTime(end).build())
            .addAggregationType(STEPS_COUNT_TOTAL)
            .apply { if (source != null) addDataOriginsFilter(DataOrigin.Builder().setPackageName(source).build()) }
            .build()
        val outcome = object : OutcomeReceiver<AggregateRecordsResponse<Long>, HealthConnectException> {
            override fun onResult(result: AggregateRecordsResponse<Long>) =
                waiting.resume(result.toStepsTotal())

            override fun onError(error: HealthConnectException) = waiting.resume(null)
        }
        try {
            manager.aggregate(request, Executor(Runnable::run), outcome)
        } catch (_: SecurityException) {
            waiting.resume(null)
        } catch (_: IllegalStateException) {
            waiting.resume(null)
        }
    }

    private fun AggregateRecordsResponse<Long>.toStepsTotal() = StepsTotal(
        count = get(STEPS_COUNT_TOTAL) ?: 0L,
        sources = getDataOrigins(STEPS_COUNT_TOTAL).mapNotNullTo(mutableSetOf()) { it.packageName },
    )
}
