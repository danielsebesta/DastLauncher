package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "custom_label")
internal data class CustomLabelEntity(
    @PrimaryKey val identity: String,
    val kind: String,
    val packageName: String,
    val activityClass: String?,
    val shortcutId: String?,
    val profile: String,
    val label: String,
)

internal fun CustomLabelEntity.toCustomLabel(): CustomLabel {
    val target = when (kind) {
        KIND_APP -> LibraryTarget.App(
            AppKey(
                packageName = packageName,
                activityClass = checkNotNull(activityClass),
                profile = parseProfile(profile),
            ),
        )

        KIND_SHORTCUT -> LibraryTarget.Shortcut(
            ShortcutKey(
                packageName = packageName,
                shortcutId = checkNotNull(shortcutId),
                profile = parseProfile(profile),
            ),
        )

        else -> error("Unexpected label kind $kind")
    }
    return CustomLabel(target = target, label = label)
}

internal fun LibraryTarget.toLabelEntity(identity: String, label: String): CustomLabelEntity = when (this) {
    is LibraryTarget.App -> CustomLabelEntity(
        identity = identity,
        kind = KIND_APP,
        packageName = key.packageName,
        activityClass = key.activityClass,
        shortcutId = null,
        profile = checkNotNull(key.profile.stored()),
        label = label,
    )

    is LibraryTarget.Shortcut -> CustomLabelEntity(
        identity = identity,
        kind = KIND_SHORTCUT,
        packageName = key.packageName,
        activityClass = null,
        shortcutId = key.shortcutId,
        profile = checkNotNull(key.profile.stored()),
        label = label,
    )
}
