package com.buildxide.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.buildxide.data.local.entity.OpenFileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OpenFileDao {

    @Query("SELECT * FROM open_files WHERE projectId = :projectId ORDER BY tabIndex")
    fun getOpenFilesByProject(projectId: Long): Flow<List<OpenFileEntity>>

    @Query("SELECT * FROM open_files WHERE id = :fileId")
    suspend fun getFileById(fileId: Long): OpenFileEntity?

    @Query("SELECT * FROM open_files WHERE projectId = :projectId AND filePath = :filePath")
    suspend fun getFileByPath(projectId: Long, filePath: String): OpenFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: OpenFileEntity): Long

    @Update
    suspend fun updateFile(file: OpenFileEntity)

    @Delete
    suspend fun deleteFile(file: OpenFileEntity)

    @Query("UPDATE open_files SET isModified = :isModified WHERE id = :fileId")
    suspend fun setFileModified(fileId: Long, isModified: Boolean)

    @Query("DELETE FROM open_files WHERE projectId = :projectId")
    suspend fun deleteAllFilesForProject(projectId: Long)
}
