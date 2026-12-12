package dev.sebesta.dastlauncher.data.library

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface FolderDao {
    @Query("SELECT * FROM folder ORDER BY id")
    fun observeFolders(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folder_member ORDER BY position")
    fun observeMembers(): Flow<List<FolderMemberEntity>>

    @Query("SELECT * FROM folder ORDER BY id")
    suspend fun listFolders(): List<FolderEntity>

    @Query("SELECT * FROM folder_member ORDER BY position")
    suspend fun listMembers(): List<FolderMemberEntity>

    @Insert
    suspend fun insertFolder(folder: FolderEntity): Long

    @Insert
    suspend fun insertMembers(members: List<FolderMemberEntity>)

    @Query("UPDATE folder SET name = :name WHERE id = :folderId")
    suspend fun rename(folderId: Long, name: String): Int

    @Query("DELETE FROM folder WHERE id = :folderId")
    suspend fun deleteFolder(folderId: Long)

    @Query("DELETE FROM folder_member WHERE folderId = :folderId")
    suspend fun deleteMembersOfFolder(folderId: Long)

    @Query("DELETE FROM folder_member WHERE identity = :identity")
    suspend fun deleteMembersByIdentity(identity: String)
}
