package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

internal const val BLUETOOTH_GLANCE_STORE = "bluetooth_glance_preferences"

internal val Context.bluetoothGlanceStore: DataStore<Preferences> by preferencesDataStore(
    name = BLUETOOTH_GLANCE_STORE,
)

/**
 * The Bluetooth glance settings: the on/off switch, the pinned device and the per-device alias/icon
 * overrides. Off by default, so a fresh install never asks for `BLUETOOTH_CONNECT`. The pinned address
 * and the override keys are device addresses, so this store stays on the device: it is not exported to
 * a backup, and reset clears it like the other glance stores.
 */
interface BluetoothGlancePreferences {
    val enabled: Boolean

    /** The device the user pinned for the glance row, or null for automatic choice. On-device only. */
    val pinnedAddress: String?

    val overrides: Map<String, BluetoothDeviceOverride>
}

/** [BluetoothGlancePreferences] the menu sheet and the device picker can change. */
interface MutableBluetoothGlancePreferences : BluetoothGlancePreferences {
    val changes: StateFlow<BluetoothGlancePreferences>

    suspend fun setEnabled(on: Boolean)

    suspend fun setPinnedAddress(address: String?)

    /** Stores [override] for [address]; an empty override removes the entry instead of storing blanks. */
    suspend fun setOverride(address: String, override: BluetoothDeviceOverride)
}

internal data class DefaultBluetoothGlancePreferences(
    override val enabled: Boolean = false,
    override val pinnedAddress: String? = null,
    override val overrides: Map<String, BluetoothDeviceOverride> = emptyMap(),
) : BluetoothGlancePreferences

@Singleton
internal class DataStoreBluetoothGlancePreferences internal constructor(
    private val store: DataStore<Preferences>,
) : MutableBluetoothGlancePreferences {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.bluetoothGlanceStore)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val snapshot = MutableStateFlow(DefaultBluetoothGlancePreferences())

    override val changes: StateFlow<BluetoothGlancePreferences> = snapshot.asStateFlow()

    init {
        scope.launch {
            store.data.map(::decode).collect { snapshot.value = it }
        }
    }

    override val enabled: Boolean get() = snapshot.value.enabled

    override val pinnedAddress: String? get() = snapshot.value.pinnedAddress

    override val overrides: Map<String, BluetoothDeviceOverride> get() = snapshot.value.overrides

    override suspend fun setEnabled(on: Boolean) {
        store.edit { preferences -> preferences[ENABLED] = on }
    }

    override suspend fun setPinnedAddress(address: String?) {
        store.edit { preferences ->
            if (address == null) preferences.remove(PINNED_ADDRESS) else preferences[PINNED_ADDRESS] = address
        }
    }

    override suspend fun setOverride(address: String, override: BluetoothDeviceOverride) {
        val cleaned = BluetoothDeviceOverride(
            alias = override.alias?.trim()?.takeIf { it.isNotEmpty() }?.take(MAX_ALIAS_LENGTH),
            icon = override.icon,
        )
        val next = if (cleaned.isEmpty) {
            snapshot.value.overrides - address
        } else {
            snapshot.value.overrides + (address to cleaned)
        }
        store.edit { preferences -> preferences[OVERRIDES] = BluetoothOverrideCodec.encode(next) }
    }

    private companion object {
        const val MAX_ALIAS_LENGTH = 40

        val ENABLED = booleanPreferencesKey("enabled")
        val PINNED_ADDRESS = stringPreferencesKey("pinned_address")
        val OVERRIDES = stringPreferencesKey("overrides")

        fun decode(preferences: Preferences): DefaultBluetoothGlancePreferences = DefaultBluetoothGlancePreferences(
            enabled = preferences[ENABLED] ?: false,
            pinnedAddress = preferences[PINNED_ADDRESS]?.takeIf { it.isNotBlank() },
            overrides = BluetoothOverrideCodec.decode(preferences[OVERRIDES]),
        )
    }
}

/**
 * One override per line as `address|icon|alias`, with the alias percent-escaped so a name the user typed
 * cannot break the line format. Decoding skips malformed lines instead of failing the whole store: a
 * hand-edited or half-written value loses that device's override, not the switch beside it.
 */
internal object BluetoothOverrideCodec {
    fun encode(overrides: Map<String, BluetoothDeviceOverride>): String =
        overrides.entries
            .filter { !it.value.isEmpty }
            .sortedBy { it.key }
            .joinToString("\n") { (address, override) ->
                listOf(address, override.icon?.name.orEmpty(), escape(override.alias.orEmpty())).joinToString("|")
            }

    fun decode(stored: String?): Map<String, BluetoothDeviceOverride> {
        if (stored.isNullOrBlank()) return emptyMap()
        return stored.lineSequence().mapNotNull { line ->
            val parts = line.split("|", limit = 3)
            if (parts.size < 2 || parts[0].isBlank()) return@mapNotNull null
            val override = BluetoothDeviceOverride(
                alias = parts.getOrNull(2)?.let(::unescape)?.trim()?.takeIf { it.isNotEmpty() },
                icon = BluetoothDeviceIcon.entries.firstOrNull { it.name == parts[1] },
            )
            if (override.isEmpty) null else parts[0] to override
        }.toMap()
    }

    private fun escape(value: String): String = value
        .replace("%", "%25")
        .replace("|", "%7C")
        .replace("\n", "%0A")
        .replace("\r", "%0D")

    private fun unescape(value: String): String = value
        .replace("%0D", "\r", ignoreCase = true)
        .replace("%0A", "\n", ignoreCase = true)
        .replace("%7C", "|", ignoreCase = true)
        .replace("%25", "%", ignoreCase = true)
}
