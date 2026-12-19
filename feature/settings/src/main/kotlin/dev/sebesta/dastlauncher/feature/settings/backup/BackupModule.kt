package dev.sebesta.dastlauncher.feature.settings.backup

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Module
@InstallIn(SingletonComponent::class)
internal interface BackupModule {
    @Binds
    fun exportRequestSource(source: StoreExportRequestSource): ExportRequestSource

    @Binds
    fun importRequestSource(source: StoreImportRequestSource): ImportRequestSource

    @Binds
    fun backupApplier(applier: StoreBackupApplier): BackupApplier

    @Binds
    fun installOriginSource(source: GuardInstallOriginSource): InstallOriginSource

    @Binds
    fun backupDocuments(documents: ResolverBackupDocuments): BackupDocuments

    @Binds
    fun backupUndoCopyStore(store: FileBackupUndoCopyStore): BackupUndoCopyStore

    companion object {
        @Provides
        @IntoSet
        fun undoCopyResettableStore(@ApplicationContext context: Context): ResettableStore =
            object : ResettableStore {
                override val name: String = FileBackupUndoCopyStore.FILE_NAME

                override suspend fun reset() {
                    withContext(Dispatchers.IO) { FileBackupUndoCopyStore.file(context).delete() }
                }
            }
    }
}
