package dev.sebesta.dastlauncher.data.icons.choice

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.IconsScope
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DataStorePerAppIconChoiceRepository @Inject constructor(
    @IconChoiceDataStore private val store: DataStore<Preferences>,
    @IconsScope private val scope: CoroutineScope,
) : PerAppIconChoiceRepository, PerAppIconChoiceSource {
    override val choices: Flow<Map<AppEntryId, PerAppIconChoice>> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences -> preferences.asChoiceMap() }

    override suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice): Boolean {
        val encoded = IconChoiceCodec.encode(choice)
        // A choice that does not encode used to delete the stored row and look like a tap that did nothing.
        // Automatic, and a converted app icon reset to neutral, are the two choices that store no row.
        val storesNoRow = choice == PerAppIconChoice.Automatic ||
            (choice is PerAppIconChoice.ConvertedAppIcon && choice.conversion.isNeutral)
        if (encoded == null && !storesNoRow) return false
        store.edit { preferences ->
            val key = preferenceKey(id)
            if (encoded == null) preferences.remove(key) else preferences[key] = encoded
        }
        // Publish before returning: the pipeline reads storedChoice blocking, and the collecting coroutine
        // below may not have run yet when the list redraws, which left the old icon on screen.
        snapshotChoices = if (encoded == null) {
            snapshotChoices - id
        } else {
            snapshotChoices + (id to choice)
        }
        return true
    }

    override suspend fun clearChoice(id: AppEntryId) {
        setChoice(id, PerAppIconChoice.Automatic)
    }

    override fun storedChoice(id: AppEntryId): PerAppIconChoice = snapshotChoices[id] ?: PerAppIconChoice.Automatic

    @Volatile
    private var snapshotChoices: Map<AppEntryId, PerAppIconChoice> = emptyMap()

    init {
        scope.launch {
            choices.collect { snapshotChoices = it }
        }
    }

    private fun Preferences.asChoiceMap(): Map<AppEntryId, PerAppIconChoice> = asMap()
        .mapNotNull { (key, value) ->
            val id = key.name.decodeEntryId() ?: return@mapNotNull null
            val choice = (value as? String)?.let(IconChoiceCodec::decode) ?: return@mapNotNull null
            id to choice
        }
        .toMap()

    private fun preferenceKey(id: AppEntryId) = stringPreferencesKey(id.encodeStoreKey())

    private fun AppEntryId.encodeStoreKey(): String = "$profileSerial|$packageName|$activityName"

    private companion object {
        private const val KEY_FIELDS = 3
    }

    private fun String.decodeEntryId(): AppEntryId? {
        val parts = split("|", limit = KEY_FIELDS)
        if (parts.size != KEY_FIELDS) return null
        val serial = parts[0].toLongOrNull() ?: return null
        return AppEntryId(parts[1], parts[2], profileSerial = serial)
    }
}

/** Blocking read of the latest stored choice for [IconPipeline]. */
internal interface PerAppIconChoiceSource {
    fun storedChoice(id: AppEntryId): PerAppIconChoice
}
