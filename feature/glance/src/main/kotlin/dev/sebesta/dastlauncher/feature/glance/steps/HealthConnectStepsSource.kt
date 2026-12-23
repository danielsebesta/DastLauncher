package dev.sebesta.dastlauncher.feature.glance.steps

import android.content.Context
import android.content.pm.PackageManager
import android.health.connect.HealthConnectManager
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class HealthConnectStepsSource @Inject constructor(
    @ApplicationContext private val context: Context,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
) : StepsSource {
    private val reader by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            context.getSystemService(HealthConnectManager::class.java)?.let(::HealthConnectReader)
        } else {
            null
        }
    }

    override suspend fun access(): StepsAccess = withContext(dispatcher) {
        when {
            reader == null -> StepsAccess.Unavailable
            isGranted() -> StepsAccess.Granted
            else -> StepsAccess.Missing
        }
    }

    override suspend fun today(): DailySteps? = withContext(dispatcher) {
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return@withContext null
        val health = reader ?: return@withContext null
        val start = today.atStartOfDay()
        val total = health.stepsBetween(start, now) ?: return@withContext null
        val source = primaryStepsSource(
            sources = total.sources,
            canOpen = { context.packageManager.getLaunchIntentForPackage(it) != null },
            countOf = { health.stepsBetween(start, now, it)?.count ?: 0L },
        )
        DailySteps(today, total.count, source)
    }

    private fun isGranted(): Boolean =
        context.checkSelfPermission(StepsSource.PERMISSION) == PackageManager.PERMISSION_GRANTED
}
