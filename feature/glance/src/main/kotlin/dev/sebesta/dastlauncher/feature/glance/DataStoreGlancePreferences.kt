package dev.sebesta.dastlauncher.feature.glance

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.isStored
import dev.sebesta.dastlauncher.core.datastore.readableData
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

internal const val GLANCE_PREFERENCES_STORE = "glance_preferences"

internal val Context.glancePreferencesStore: DataStore<Preferences> by preferencesDataStore(
    name = GLANCE_PREFERENCES_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

@Singleton
internal class DataStoreGlancePreferences internal constructor(
    private val store: DataStore<Preferences>,
) : MutableGlancePreferences {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.glancePreferencesStore)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val loaded = CompletableDeferred<Unit>()
    private val snapshot = MutableStateFlow(DefaultGlancePreferences())

    override val changes: StateFlow<GlancePreferences> = snapshot.asStateFlow()

    init {
        scope.launch {
            store.readableData().collect { preferences ->
                snapshot.value = decode(preferences)
                if (preferences.isStored) loaded.complete(Unit)
            }
        }
    }

    override suspend fun awaitLoaded() = loaded.await()

    override val clockTapAction: GlanceTapAction get() = snapshot.value.clockTapAction

    override val dateTapAction: GlanceTapAction get() = snapshot.value.dateTapAction

    override val nextEvent: Boolean get() = snapshot.value.nextEvent

    override val nextAlarm: Boolean get() = snapshot.value.nextAlarm

    override val batteryMode: BatteryMode get() = snapshot.value.batteryMode

    override val showRunningTimer: Boolean get() = snapshot.value.showRunningTimer

    override val weather: Boolean get() = snapshot.value.weather

    override val clockStyle: GlanceClockStyle get() = snapshot.value.clockStyle

    override val dotMatrix: DotMatrixClockOptions get() = snapshot.value.dotMatrix

    override suspend fun setNextEvent(on: Boolean) {
        store.edit { preferences -> preferences[NEXT_EVENT] = on }
    }

    override suspend fun setNextAlarm(on: Boolean) {
        store.edit { preferences -> preferences[NEXT_ALARM] = on }
    }

    override suspend fun setShowRunningTimer(on: Boolean) {
        store.edit { preferences -> preferences[SHOW_RUNNING_TIMER] = on }
    }

    override suspend fun setWeather(on: Boolean) {
        store.edit { preferences -> preferences[WEATHER] = on }
    }

    override suspend fun setBatteryMode(mode: BatteryMode) {
        store.edit { preferences -> preferences[BATTERY_MODE] = mode.name }
    }

    override suspend fun setBatteryPercentage(on: Boolean) {
        setBatteryMode(if (on) BatteryMode.Always else BatteryMode.Smart)
    }

    override suspend fun setClockStyle(style: GlanceClockStyle) {
        store.edit { preferences -> preferences[CLOCK_STYLE] = style.id }
    }

    override suspend fun setDotMatrixOptions(options: DotMatrixClockOptions) {
        val shown = options.normalized()
        store.edit { preferences ->
            preferences[DOT_MATRIX_BRIGHTNESS] = shown.brightnessPercent
            preferences[DOT_MATRIX_DOT_SIZE] = shown.dotSizePercent
            preferences[DOT_MATRIX_SECONDS] = shown.showSeconds
            preferences[DOT_MATRIX_DATE] = shown.showDate
        }
    }

    override suspend fun setClockTapAction(action: GlanceTapAction) {
        store.edit { preferences -> preferences[CLOCK_TAP_ACTION] = GlanceTapActionCodec.encode(action) }
    }

    override suspend fun setDateTapAction(action: GlanceTapAction) {
        store.edit { preferences -> preferences[DATE_TAP_ACTION] = GlanceTapActionCodec.encode(action) }
    }

    private companion object {
        val NEXT_EVENT = booleanPreferencesKey("next_event")
        val NEXT_ALARM = booleanPreferencesKey("next_alarm")
        val SHOW_RUNNING_TIMER = booleanPreferencesKey("show_running_timer")
        val WEATHER = booleanPreferencesKey("weather")
        val BATTERY_MODE = stringPreferencesKey("battery_mode")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val DOT_MATRIX_BRIGHTNESS = intPreferencesKey("dot_matrix_brightness_percent")
        val DOT_MATRIX_DOT_SIZE = intPreferencesKey("dot_matrix_dot_size_percent")
        val DOT_MATRIX_SECONDS = booleanPreferencesKey("dot_matrix_show_seconds")
        val DOT_MATRIX_DATE = booleanPreferencesKey("dot_matrix_show_date")
        val CLOCK_TAP_ACTION = stringPreferencesKey("clock_tap_action")
        val DATE_TAP_ACTION = stringPreferencesKey("date_tap_action")

        fun decode(preferences: Preferences): DefaultGlancePreferences = DefaultGlancePreferences(
            clockTapAction = GlanceTapActionCodec.decode(
                preferences[CLOCK_TAP_ACTION],
                GlanceTapAction.ClockDefault,
            ),
            dateTapAction = GlanceTapActionCodec.decode(
                preferences[DATE_TAP_ACTION],
                GlanceTapAction.DateDefault,
            ),
            nextEvent = preferences[NEXT_EVENT] ?: false,
            nextAlarm = preferences[NEXT_ALARM] ?: true,
            showRunningTimer = preferences[SHOW_RUNNING_TIMER] ?: true,
            weather = preferences[WEATHER] ?: false,
            batteryMode = preferences[BATTERY_MODE]?.let { name ->
                BatteryMode.entries.firstOrNull { it.name == name }
            } ?: BatteryMode.Smart,
            clockStyle = GlanceClockStyle.fromStored(preferences[CLOCK_STYLE]),
            dotMatrix = DotMatrixClockOptions(
                brightnessPercent = preferences[DOT_MATRIX_BRIGHTNESS]
                    ?: DotMatrixClockOptions.DEFAULT_BRIGHTNESS_PERCENT,
                dotSizePercent = preferences[DOT_MATRIX_DOT_SIZE]
                    ?: DotMatrixClockOptions.DEFAULT_DOT_SIZE_PERCENT,
                showSeconds = preferences[DOT_MATRIX_SECONDS] ?: false,
                showDate = preferences[DOT_MATRIX_DATE] ?: false,
            ).normalized(),
        )
    }
}
