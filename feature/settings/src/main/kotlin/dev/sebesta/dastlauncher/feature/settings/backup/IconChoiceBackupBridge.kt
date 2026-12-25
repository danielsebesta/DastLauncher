package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.icons.choice.IconChoiceNotation
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.flow.first
import javax.inject.Inject

internal class IconChoiceBackupBridge @Inject constructor(
    private val choices: PerAppIconChoiceRepository,
    private val appIndex: AppIndexRepository,
) {
    suspend fun exported(): List<IconChoice> {
        val profiles = appIndex.index.value.profiles
        return choices.choices.first().mapNotNull { (id, choice) ->
            val kind = kindOfSerial(id.profileSerial, profiles) ?: return@mapNotNull null
            val notation = IconChoiceNotation.write(choice) ?: return@mapNotNull null
            val pack = choice as? PerAppIconChoice.PackDrawable
            IconChoice(
                app = AppReference(id.packageName, id.activityName, kind),
                packPackage = pack?.packPackage.orEmpty(),
                iconName = pack?.drawableName.orEmpty(),
                notation = notation,
            )
        }.sortedWith(compareBy({ it.app.profileKind }, { it.app.packageName }, { it.app.activityName }))
    }

    suspend fun snapshot(): Map<AppEntryId, PerAppIconChoice> = portable(choices.choices.first())

    suspend fun apply(restored: List<IconChoice>) {
        val profiles = appIndex.index.value.profiles
        val wanted = restored.mapNotNull { record ->
            val serial = serialOfKind(record.app.profileKind, profiles) ?: return@mapNotNull null
            val choice = choiceOf(record) ?: return@mapNotNull null
            AppEntryId(record.app.packageName, record.app.activityName, serial) to choice
        }.toMap()
        restore(wanted - galleryPictures())
    }

    suspend fun restore(wanted: Map<AppEntryId, PerAppIconChoice>) {
        for (id in snapshot().keys - wanted.keys) {
            choices.clearChoice(id)
        }
        for ((id, choice) in wanted) {
            check(choices.setChoice(id, choice)) { WRITE_REFUSED }
        }
    }

    private suspend fun galleryPictures(): Set<AppEntryId> =
        choices.choices.first().filterValues { it is PerAppIconChoice.PickedImage }.keys

    private fun portable(all: Map<AppEntryId, PerAppIconChoice>): Map<AppEntryId, PerAppIconChoice> {
        val profiles = appIndex.index.value.profiles
        return all.filter { (id, choice) ->
            IconChoiceNotation.isPortable(choice) && kindOfSerial(id.profileSerial, profiles) != null
        }
    }

    private fun choiceOf(record: IconChoice): PerAppIconChoice? =
        record.notation?.let(IconChoiceNotation::read)
            ?: PerAppIconChoice.PackDrawable(record.packPackage, record.iconName, loads = true)
                .takeIf { record.packPackage.isNotBlank() && record.iconName.isNotBlank() }

    private companion object {
        const val WRITE_REFUSED = "An icon choice was refused while restoring a backup"
    }
}
